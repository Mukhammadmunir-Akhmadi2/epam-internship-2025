import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';  // Importing necessary modules from react-router-dom
import Home from './pages/Home/Home';  // Importing the Home page component
import Coach from './components/coach/coachprofile/Coach';  // Importing the Coach profile component
import Coaches from './pages/Coaches/Coaches';  // Importing the Coaches list page component
import './App.css';  // Importing global styles
import SignUp from './pages/SignUp/SignUp';  // Importing the Sign-Up page component
import LoginPage from './pages/Login/LoginPage';  // Importing the Login page component
import Workouts from './pages/Workouts/Workouts';  // Importing the Workouts page component
import Layout from './shared/Layout';  // Importing the shared layout component (the common structure of the app)

function App() {
  return (
    <>
      {/* Wrap the entire routing structure inside a Router */}
      <Router>
        <Routes>
          {/* Define the layout route with a nested structure */}
          <Route path='/' element={<Layout />}>
            {/* Nested Routes under the Layout component */}
            <Route index element={<Home />} />  {/* Default Home page route */}
            <Route path='/workouts' element={<Workouts />} />  {/* Workouts page route */}
            <Route path='/coach/:coachId' element={<Coach />} />  {/* Dynamic route for a coach profile */}
            <Route path='/coaches' element={<Coaches />} />  {/* Coaches list page route */}
            <Route path='/coaches/:coachId' element={<Coach />} />  {/* Another dynamic coach profile route */}
          </Route>
          
          {/* Routes for standalone pages */}
          <Route path='/signin' element={<LoginPage />} />  {/* Login page route */}
          <Route path='/signup' element={<SignUp />} />  {/* Sign-Up page route */}
        </Routes>
      </Router>
    </>
  );
}

export default App;
