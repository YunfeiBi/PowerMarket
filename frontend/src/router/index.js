import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue')
    },
    {
        path: '/',
        component: () => import('../views/Layout.vue'),
        redirect: '/dashboard',
        children: [
            { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '系统首页' } },
            { path: 'load-data', name: 'LoadData', component: () => import('../views/LoadData.vue'), meta: { title: '负荷数据管理' } },
            { path: 'price-data', name: 'PriceData', component: () => import('../views/PriceData.vue'), meta: { title: '电价数据管理' } },
            { path: 'prediction', name: 'Prediction', component: () => import('../views/Prediction.vue'), meta: { title: '智能预测' } },
            { path: 'load-curve', name: 'LoadCurve', component: () => import('../views/LoadCurve.vue'), meta: { title: '负荷曲线' } },
            { path: 'price-curve', name: 'PriceCurve', component: () => import('../views/PriceCurve.vue'), meta: { title: '电价曲线' } },
            { path: 'anomaly', name: 'Anomaly', component: () => import('../views/Anomaly.vue'), meta: { title: '异常监测' } },
            { path: 'market', name: 'Market', component: () => import('../views/Market.vue'), meta: { title: '市场态势' } },
            { path: 'model-compare', name: 'ModelCompare', component: () => import('../views/ModelCompare.vue'), meta: { title: '模型对比' } },
            { path: 'feature', name: 'Feature', component: () => import('../views/Feature.vue'), meta: { title: '特征工程' } },
            { path: 'users', name: 'Users', component: () => import('../views/Users.vue'), meta: { title: '用户管理' } }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    if (to.path !== '/login' && !token) {
        next('/login')
    } else {
        next()
    }
})

export default router
