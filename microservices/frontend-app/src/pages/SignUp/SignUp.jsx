/**
 * SignUp Component
 * 
 * This component renders a sign-up form for users to create an account. 
 * It collects the following user data: first name, last name, email, password, fitness target, and preferred activity. 
 * The form has validations for required fields and password complexity.
 * After a successful sign-up, the user is navigated to the sign-in page.
 */

import { useMutation } from '@tanstack/react-query'; // Importing React Query's useMutation hook to handle sign-up API request
import { App, Button, Form, Input, Select, notification } from 'antd'; // Importing UI components from Ant Design
import { Link } from 'react-router'; // Link component from react-router for navigating to the sign-in page
import { signup } from '../../api'; // Importing the signup API function to handle sign-up request
import bg from '/assets/login-bg.png'; // Importing the background image for the sign-up page
import { useNavigate } from 'react-router'; // useNavigate hook for programmatic navigation

import './Signup.scss'; // Importing the SCSS file for styling

// Temporary data for fitness targets and activities for selection
const tempTarget = [
  { label: 'Lose Weight', value: 'LOSE_WEIGHT' },
  { label: 'Gain Weight', value: 'GAIN_WEIGHT' },
  { label: 'Improve Flexibility', value: 'IMPROVE_FLEXIBILITY' },
  { label: 'General Fitness', value: 'GENERAL_FITNESS' },
  { label: 'Build Muscle', value: 'BUILD_MUSCLE' },
  { label: 'Rehabilitation / Recovery', value: 'REHABILITATION_RECOVERY' },
];

// Temporary data for preferred activities
const tempActivity = [
  { label: 'Yoga', value: 'YOGA' },
  { label: 'Pilates', value: 'PILATES' },
  { label: 'Climbing', value: 'CLIMBING' },
  { label: 'Strength Training', value: 'STRENGTH' },
  { label: 'Weights', value: 'WEIGHTS' },
  { label: 'Flexibility', value: 'FLEXIBILITY' },
  { label: 'CrossFit', value: 'CROSS_FIT' },
  { label: 'Cardio Training', value: 'CARDIO' },
  { label: 'Rehabilitation', value: 'REHABILITATION' },
];

export default function SignUp() {
  const [form] = Form.useForm(); // Creating the Ant Design Form instance
  const navigate = useNavigate(); // Hook to programmatically navigate to a different route

  // Mutation for handling the sign-up API request
  const { mutate, isPending } = useMutation({
    mutationKey: ['signup'], // Key for the mutation
    mutationFn: signup, // API function for signing up a user
    onSuccess: (data) => {
      notification.success({ message: data.message }); // Show success notification
      navigate('/signin'); // Navigate to the sign-in page on successful sign-up
    },
    onError: (err) => {
      const errorMessage = err.response?.data?.message || 'Sign-up failed'; // Extract error message from API response
      notification.error({ message: errorMessage }); // Show error notification
    },
  });

  return (
    <div className="signup-container">
      {/* Form Section for User Information */}
      <div className="signup-container__form-section">
        <div className="signup-form">
          {/* Welcome Text */}
          <p className="signup-form__welcome">Let's get you started</p>

          {/* Title for the form */}
          <h1 className="signup-form__title">Create an Account</h1>

          {/* Form component to handle user input */}
          <Form
            form={form} // Binding form instance
            layout="vertical" // Layout for form items
            onFinish={mutate} // Handle form submission by calling the mutate function
            disabled={isPending} // Disable form when API request is pending
          >
            <div className="signup-form__name-group">
              {/* First Name Input */}
              <Form.Item
                label="First Name"
                name="firstName"
                rules={[
                  { required: true, message: 'Please enter your first name' },
                ]}
                className="signup-form__name-item"
              >
                <Input size="large" className="signup-form__input" />
              </Form.Item>

              {/* Last Name Input */}
              <Form.Item
                label="Last Name"
                name="lastName"
                rules={[
                  { required: true, message: 'Please enter your last name' },
                ]}
                className="signup-form__name-item"
              >
                <Input size="large" className="signup-form__input" />
              </Form.Item>
            </div>

            {/* Email Input */}
            <Form.Item
              label="Email"
              name="email"
              rules={[
                { type: 'email', required: true, message: 'Please enter a valid email' },
              ]}
            >
              <Input size="large" className="signup-form__input" />
            </Form.Item>

            {/* Password Input */}
            <Form.Item
              label="Password"
              name="password"
              rules={[
                { required: true, message: 'Please enter your password' },
                { min: 8, message: 'Password must be at least 8 characters' },
                {
                  pattern:
                    /^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/,
                  message:
                    'Password must be at least 8 characters long, contain one uppercase letter, one lowercase letter, one digit, and one special character (@$!%*?&).',
                },
              ]}
            >
              <Input.Password size="large" className="signup-form__input" />
            </Form.Item>

            {/* Fitness Target Selection */}
            <Form.Item
              label="Target"
              name="target"
              rules={[{ required: true, message: 'Please choose a target' }]}
            >
              <Select
                size="large"
                options={tempTarget} // Populating target options from the tempTarget array
                className="signup-form__select"
              />
            </Form.Item>

            {/* Preferred Activity Selection */}
            <Form.Item
              label="Preferable Activity"
              name="preferableActivity"
              rules={[{ required: true, message: 'Please choose an activity' }]}
            >
              <Select
                size="large"
                options={tempActivity} // Populating activity options from the tempActivity array
                className="signup-form__select"
              />
            </Form.Item>

            {/* Submit Button */}
            <Button
              type="primary"
              size="large"
              className="signup-form__submit"
              htmlType="submit"
              loading={isPending} // Display loading spinner while API request is in progress
            >
              Create An Account
            </Button>
          </Form>

          {/* Link to Sign-in page if user already has an account */}
          <div className="signup-form__login">
            Already have an account?{' '}
            <Link to="/signin" className="signup-form__login-link">
              Login Here
            </Link>
          </div>
        </div>
      </div>

      {/* Image Section */}
      <div className="signup-container__image-section">
        <img
          src={bg} // Background image for the sign-up page
          alt="Sign-up background"
          className="signup-container__image"
        />
      </div>
    </div>
  );
}
