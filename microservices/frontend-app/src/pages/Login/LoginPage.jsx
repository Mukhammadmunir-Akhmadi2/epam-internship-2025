// import { Link, useNavigate } from "react-router-dom"; 
// import bg from "/assets/login-bg.png";
// import { Button, Form, Input, notification } from "antd";
// import { useMutation } from "@tanstack/react-query";
// import { login } from "../../api";
// import { useAuthStore } from "../../store/auth-store";

// import "./Login.scss";

// export default function LoginPage() {
//   const [form] = Form.useForm();
//   const { setUser } = useAuthStore();
//   const navigate = useNavigate();

//   const { mutate, isPending } = useMutation({
//     mutationKey: ["login"],
//     mutationFn: login,
//     onSuccess: (data) => {
//       setUser(data.user);
//       localStorage.setItem("access_token", data.token);
//       localStorage.setItem("user", JSON.stringify(data.user)); // ✅ Fixed JSON issue
//       notification.success({ message: "Login successful!" });
//       navigate("/");
//       window.location.reload(); // ✅ Ensures immediate UI update
//     },
//     onError: (err) => {
//       const errorMessage = err.response?.data?.message || "Login failed";
//       console.log(err, errorMessage);
//       notification.error({ message: errorMessage });
//     },
//   });

//   return (
//     <div className="login-container">
//       <div className="login-container__form-section">
//         <div className="login-form">
//           <p className="login-form__welcome">Welcome back</p>
//           <h1 className="login-form__title">Log In to Your Account</h1>
//           <Form
//             form={form}
//             layout="vertical"
//             onFinish={mutate}
//             disabled={isPending}
//           >
//             <Form.Item
//               label="Email"
//               name="email"
//               rules={[
//                 { type: "email", message: "Please enter a valid email", required: true },
//               ]}
//             >
//               <Input size="large" className="login-form__input" />
//             </Form.Item>

//             <Form.Item
//               label="Password"
//               name="password"
//               rules={[
//                 { required: true, message: "Please enter your password" },
//                 { min: 8, message: "Password must be at least 8 characters" },
//               ]}
//             >
//               <Input.Password size="large" className="login-form__input" />
//             </Form.Item>
//             <Button
//               type="primary"
//               size="large"
//               className="login-form__submit"
//               htmlType="submit"
//               loading={isPending}
//             >
//               Log In
//             </Button>
//           </Form>
//           <div className="login-form__signup">
//             Don't have an account?{" "}
//             <Link to="/signup" className="login-form__signup-link">
//               Create New Account
//             </Link>
//           </div>
//         </div>
//       </div>
//       <div className="login-container__image-section">
//         <img src={bg} alt="Login background" className="login-container__image" />
//       </div>
//     </div>
//   );
// }


import { Link, useNavigate } from "react-router-dom"; 
import bg from "/assets/login-bg.png";
import { Button, Form, Input, notification } from "antd";
import { useMutation } from "@tanstack/react-query";
import { login } from "../../api";
import { useAuthStore } from "../../store/auth-store";

import "./Login.scss";

export default function LoginPage() {
  const [form] = Form.useForm();
  const { setUser } = useAuthStore();
  const navigate = useNavigate();

  const { mutate, isPending } = useMutation({
    mutationKey: ["login"],
    mutationFn: login,
    onSuccess: (data) => {
      setUser(data.user);
      localStorage.setItem("access_token", data.token);
      localStorage.setItem("user", JSON.stringify(data.user));
      notification.success({ message: "Login successful!" });

      const roleBasedRedirect = data.user.role === "COACH" ? "/workouts" : "/";
      navigate(roleBasedRedirect);
      setTimeout(() => {
        window.location.reload();
      }, 100); // Ensures immediate UI update
    },
    onError: (err) => {
      const errorMessage = err.response?.data?.message || "Login failed";
      console.log(err, errorMessage);
      notification.error({ message: errorMessage });
    },
  });

  return (
    <div className="login-container">
      <div className="login-container__form-section">
        <div className="login-form">
          <p className="login-form__welcome">Welcome back</p>
          <h1 className="login-form__title">Log In to Your Account</h1>
          <Form
            form={form}
            layout="vertical"
            onFinish={mutate}
            disabled={isPending}
          >
            <Form.Item
              label="Email"
              name="email"
              rules={[
                { type: "email", message: "Please enter a valid email", required: true },
              ]}
            >
              <Input size="large" className="login-form__input" />
            </Form.Item>

            <Form.Item
              label="Password"
              name="password"
              rules={[
                { required: true, message: "Please enter your password" },
                { min: 8, message: "Password must be at least 8 characters" },
              ]}
            >
              <Input.Password size="large" className="login-form__input" />
            </Form.Item>

            <Button
              type="primary"
              size="large"
              className="login-form__submit"
              htmlType="submit"
              loading={isPending}
            >
              Log In
            </Button>
          </Form>

          <div className="login-form__signup">
            Don't have an account?{" "}
            <Link to="/signup" className="login-form__signup-link">
              Create New Account
            </Link>
          </div>
        </div>
      </div>

      <div className="login-container__image-section">
        <img src={bg} alt="Login background" className="login-container__image" />
      </div>
    </div>
  );
}
