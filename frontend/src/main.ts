import 'element-plus/dist/index.css';
import './styles/index.scss';

import ElementPlus from 'element-plus';
import { createPinia } from 'pinia';
import { createApp } from 'vue';

import App from './App.vue';
import { setupPermissionDirective } from './directives/permission';
import router from './router/index';

const app = createApp(App);
const pinia = createPinia();

app.use(pinia);
app.use(router);
app.use(ElementPlus);
setupPermissionDirective(app);
app.mount('#app');
