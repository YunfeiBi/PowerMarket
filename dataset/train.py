"""
智能电力市场预测管理系统 - 模型训练脚本
支持: 随机森林(RF), LSTM, CNN
环境: GPU 3090 24G
"""
import os
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestRegressor
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_absolute_error, mean_squared_error
import joblib
import torch
import torch.nn as nn
from torch.utils.data import DataLoader, TensorDataset

# ============ 数据生成（模拟真实电力数据） ============
def generate_power_data(n_days=365):
    np.random.seed(42)
    records = []
    for day in range(n_days):
        for hour in range(24):
            hour_factor = 1.0 + 0.35 * np.sin((hour - 6) * np.pi / 12)
            week_factor = 1.0 if (day % 7) < 5 else 0.85
            temp = 15 + 15 * np.sin((day - 80) * 2 * np.pi / 365) + np.random.normal(0, 3)
            humidity = 50 + 20 * np.sin(day * 2 * np.pi / 365) + np.random.normal(0, 10)
            wind = abs(np.random.normal(5, 3))
            base_load = 50000
            load = base_load * hour_factor * week_factor * (1 + 0.01 * (temp - 20)) * (0.97 + np.random.random() * 0.06)
            records.append({
                'day': day, 'hour': hour, 'day_of_week': day % 7,
                'temperature': round(temp, 2), 'humidity': round(min(max(humidity, 10), 100), 2),
                'wind_speed': round(wind, 2), 'is_holiday': 1 if (day % 7) >= 5 else 0,
                'load_value': round(load, 2)
            })
    return pd.DataFrame(records)

# ============ 特征工程 ============
def feature_engineering(df):
    df['hour_sin'] = np.sin(2 * np.pi * df['hour'] / 24)
    df['hour_cos'] = np.cos(2 * np.pi * df['hour'] / 24)
    df['dow_sin'] = np.sin(2 * np.pi * df['day_of_week'] / 7)
    df['dow_cos'] = np.cos(2 * np.pi * df['day_of_week'] / 7)
    df['load_lag_1'] = df['load_value'].shift(1).fillna(method='bfill')
    df['load_lag_24'] = df['load_value'].shift(24).fillna(method='bfill')
    df['load_lag_168'] = df['load_value'].shift(168).fillna(method='bfill')
    df['load_rolling_24'] = df['load_value'].rolling(24, min_periods=1).mean()
    feature_cols = ['hour_sin', 'hour_cos', 'dow_sin', 'dow_cos', 'temperature',
                    'humidity', 'wind_speed', 'is_holiday', 'load_lag_1', 'load_lag_24',
                    'load_lag_168', 'load_rolling_24']
    return df, feature_cols

# ============ 随机森林训练 ============
def train_random_forest(X_train, y_train, X_test, y_test):
    print("\n========== 训练随机森林模型 ==========")
    rf = RandomForestRegressor(n_estimators=200, max_depth=15, min_samples_split=5,
                                n_jobs=-1, random_state=42)
    rf.fit(X_train, y_train)
    y_pred = rf.predict(X_test)
    mae = mean_absolute_error(y_test, y_pred)
    rmse = np.sqrt(mean_squared_error(y_test, y_pred))
    mape = np.mean(np.abs((y_test - y_pred) / y_test)) * 100
    print(f"RF - MAE: {mae:.2f}, RMSE: {rmse:.2f}, MAPE: {mape:.2f}%")
    joblib.dump(rf, 'models/random_forest.pkl')
    print("模型已保存: models/random_forest.pkl")
    return rf

# ============ LSTM模型 ============
class LSTMModel(nn.Module):
    def __init__(self, input_size, hidden_size=128, num_layers=2):
        super().__init__()
        self.lstm = nn.LSTM(input_size, hidden_size, num_layers, batch_first=True, dropout=0.2)
        self.fc = nn.Sequential(nn.Linear(hidden_size, 64), nn.ReLU(), nn.Linear(64, 1))

    def forward(self, x):
        out, _ = self.lstm(x)
        return self.fc(out[:, -1, :])

def train_lstm(X_train, y_train, X_test, y_test, feature_count):
    print("\n========== 训练LSTM模型 ==========")
    device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
    print(f"使用设备: {device}")

    seq_len = 24
    X_tr_seq, y_tr_seq = create_sequences(X_train, y_train, seq_len)
    X_te_seq, y_te_seq = create_sequences(X_test, y_test, seq_len)

    train_ds = TensorDataset(torch.FloatTensor(X_tr_seq), torch.FloatTensor(y_tr_seq))
    train_dl = DataLoader(train_ds, batch_size=64, shuffle=True)

    model = LSTMModel(feature_count).to(device)
    optimizer = torch.optim.Adam(model.parameters(), lr=0.001)
    criterion = nn.MSELoss()

    for epoch in range(50):
        model.train()
        total_loss = 0
        for xb, yb in train_dl:
            xb, yb = xb.to(device), yb.to(device)
            pred = model(xb).squeeze()
            loss = criterion(pred, yb)
            optimizer.zero_grad()
            loss.backward()
            optimizer.step()
            total_loss += loss.item()
        if (epoch + 1) % 10 == 0:
            print(f"Epoch {epoch+1}/50, Loss: {total_loss/len(train_dl):.4f}")

    model.eval()
    with torch.no_grad():
        X_te_t = torch.FloatTensor(X_te_seq).to(device)
        y_pred = model(X_te_t).squeeze().cpu().numpy()
    mae = mean_absolute_error(y_te_seq, y_pred)
    rmse = np.sqrt(mean_squared_error(y_te_seq, y_pred))
    mape = np.mean(np.abs((y_te_seq - y_pred) / y_te_seq)) * 100
    print(f"LSTM - MAE: {mae:.2f}, RMSE: {rmse:.2f}, MAPE: {mape:.2f}%")
    torch.save(model.state_dict(), 'models/lstm_model.pth')
    print("模型已保存: models/lstm_model.pth")

# ============ CNN模型 ============
class CNNModel(nn.Module):
    def __init__(self, input_size, seq_len=24):
        super().__init__()
        self.conv = nn.Sequential(
            nn.Conv1d(input_size, 64, 3, padding=1), nn.ReLU(), nn.MaxPool1d(2),
            nn.Conv1d(64, 128, 3, padding=1), nn.ReLU(), nn.MaxPool1d(2),
            nn.Conv1d(128, 64, 3, padding=1), nn.ReLU()
        )
        self.fc = nn.Sequential(nn.Linear(64 * (seq_len // 4), 128), nn.ReLU(), nn.Dropout(0.3), nn.Linear(128, 1))

    def forward(self, x):
        x = x.permute(0, 2, 1)
        x = self.conv(x)
        x = x.flatten(1)
        return self.fc(x)

def train_cnn(X_train, y_train, X_test, y_test, feature_count):
    print("\n========== 训练CNN模型 ==========")
    device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
    seq_len = 24
    X_tr_seq, y_tr_seq = create_sequences(X_train, y_train, seq_len)
    X_te_seq, y_te_seq = create_sequences(X_test, y_test, seq_len)

    train_ds = TensorDataset(torch.FloatTensor(X_tr_seq), torch.FloatTensor(y_tr_seq))
    train_dl = DataLoader(train_ds, batch_size=64, shuffle=True)

    model = CNNModel(feature_count, seq_len).to(device)
    optimizer = torch.optim.Adam(model.parameters(), lr=0.001)
    criterion = nn.MSELoss()

    for epoch in range(50):
        model.train()
        total_loss = 0
        for xb, yb in train_dl:
            xb, yb = xb.to(device), yb.to(device)
            pred = model(xb).squeeze()
            loss = criterion(pred, yb)
            optimizer.zero_grad()
            loss.backward()
            optimizer.step()
            total_loss += loss.item()
        if (epoch + 1) % 10 == 0:
            print(f"Epoch {epoch+1}/50, Loss: {total_loss/len(train_dl):.4f}")

    model.eval()
    with torch.no_grad():
        X_te_t = torch.FloatTensor(X_te_seq).to(device)
        y_pred = model(X_te_t).squeeze().cpu().numpy()
    mae = mean_absolute_error(y_te_seq, y_pred)
    rmse = np.sqrt(mean_squared_error(y_te_seq, y_pred))
    mape = np.mean(np.abs((y_te_seq - y_pred) / y_te_seq)) * 100
    print(f"CNN - MAE: {mae:.2f}, RMSE: {rmse:.2f}, MAPE: {mape:.2f}%")
    torch.save(model.state_dict(), 'models/cnn_model.pth')
    print("模型已保存: models/cnn_model.pth")

def create_sequences(X, y, seq_len):
    X_seq, y_seq = [], []
    for i in range(len(X) - seq_len):
        X_seq.append(X[i:i+seq_len])
        y_seq.append(y[i+seq_len])
    return np.array(X_seq), np.array(y_seq)

if __name__ == '__main__':
    os.makedirs('models', exist_ok=True)
    print("生成模拟电力数据...")
    df = generate_power_data(365)
    df, feature_cols = feature_engineering(df)
    X = df[feature_cols].values
    y = df['load_value'].values
    from sklearn.preprocessing import StandardScaler
    scaler = StandardScaler()
    X = scaler.fit_transform(X)
    joblib.dump(scaler, 'models/scaler.pkl')

    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, shuffle=False)
    train_random_forest(X_train, y_train, X_test, y_test)
    train_lstm(X_train, y_train, X_test, y_test, len(feature_cols))
    train_cnn(X_train, y_train, X_test, y_test, len(feature_cols))
    print("\n全部模型训练完成！")
