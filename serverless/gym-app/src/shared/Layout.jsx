import { Outlet } from 'react-router-dom';  // Used to render child routes within the Layout component
import Header from '../components/header/header/Header';  // Importing Header component to be displayed at the top of the page
import './Layout.scss';  // Importing the SCSS file for styling the Layout

/**
 * Layout Component
 *
 * The Layout component acts as a wrapper for other pages that need a consistent structure.
 * It includes the Header component and uses the Outlet from react-router-dom to render child routes.
 * The Outlet is where the content of the specific route (like a workout page or dashboard) will be rendered.
 */
function Layout() {
  return (
    <div className="layout-container">
      {/* The Header component is always displayed */}
      <Header />
      {/* The Outlet renders the content for the specific route */}
      <Outlet />
    </div>
  );
}

export default Layout;
