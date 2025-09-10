import { notification } from 'antd';
import axios, { AxiosError } from 'axios';

export const baseURL =
	'https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy';

const request = axios.create({
	baseURL,
	//   headers: {
	//     'Content-Type': 'application/json',
	//   },
	//   timeout: 180000, // 3 mins
});

request.interceptors.request.use(
	(config) => {
		const token = localStorage.getItem('access_token');

		if (token !== null) {
			config.headers.Authorization = `Bearer ${token}`;
		}

		return config;
	},
	(error) => {
		return Promise.reject(error);
	}
);

request.interceptors.response.use(
	(response) => response.data,
	async (error) => {
		if (error.config?.method !== 'get') {
			console.error('Server returned the error below: ', error);
			if (error.status === 500) {
				notification.error({ message: 'Server error' });
			} else if (typeof error?.response?.data === 'object') {
				Object.keys(error?.response?.data).forEach((key) => {
					notification.error({ message: error?.response?.data?.[key] });
				});
			}
		}
		return Promise.reject(error);
	}
);

export default request;
