import { StrictMode } from 'react';  // Importing StrictMode to enable additional checks and warnings for potential issues in development
import { createRoot } from 'react-dom/client';  // Used to create the root for rendering in React 18 and above
import './index.css';  // Importing global styles that apply to the entire app
import App from './App.jsx';  // Importing the main App component where the routing and main logic happen
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';  // React Query components for handling server-side data fetching
import { ConfigProvider, App as AntdApp } from 'antd';  // Importing Ant Design components for UI, and App alias for Ant Design's global config
import '@ant-design/v5-patch-for-react-19';  // Necessary patch to ensure compatibility between Ant Design and React 19

// Create a new instance of the React Query client
const queryClient = new QueryClient();

createRoot(document.getElementById('root')).render(
  <StrictMode>  
    <AntdApp>  {/* Wrapping the app with Ant Design's App component to ensure all Antd components are styled properly */}
      <QueryClientProvider client={queryClient}>  {/* Providing the queryClient to the app so that React Query can manage server-side state */}
        <ConfigProvider theme={{ token: { colorPrimary: '#9EF300' } }}>  {/* Configuring Ant Design's theme, setting the primary color to a custom value */}
          <App />  {/* The main application component */}
        </ConfigProvider>
      </QueryClientProvider>
    </AntdApp>
  </StrictMode>
);
