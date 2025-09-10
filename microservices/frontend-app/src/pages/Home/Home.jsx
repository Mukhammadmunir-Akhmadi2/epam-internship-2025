/**
 * Home Component
 *
 * The `Home` component serves as the main landing page for the application.
 * It is responsible for rendering the key sections of the page, including
 * the `Content` and `Available` components. These sections provide the 
 * core content and availability information for the user.
 *
 * Key Features:
 * - Renders the `Content` and `Available` components for the page's main content.
 * - Styled using an external SCSS file for layout and design adjustments.
 * - The page content is wrapped in a `main` element with a custom CSS class.
 *
 * Usage:
 * The `Home` component is rendered as part of the overall page layout and 
 * can be displayed at the root or other designated path of the app.
 */
import React from 'react';  // Importing React to enable JSX syntax
import Content from '../../components/header/content/Content';  // Importing the Content component to display the main content
import Available from '../../components/header/available/Available';  // Importing the Available component to show availability details
import './home.scss';  // Importing the SCSS file for custom styles specific to the Home component

/**
 * Home function component
 *
 * This component renders the main content of the home page, which includes 
 * the `Content` and `Available` sections. It is styled using the 
 * `home.scss` file.
 */
function Home() {
  return (
    <>
      {/* Main wrapper for the Home content */}
      <main className='main-content'>  {/* The main content area for the Home component */}
        <Content />  {/* Renders the Content component to display the main content of the page */}
        <Available />  {/* Renders the Available component to show available options or information */}
      </main>
    </>
  );
}

/**
 * Export Home component as the default export
 * This allows the Home component to be imported into other files as needed.
 */
export default Home;  // Exporting the Home component to be used in other parts of the app
