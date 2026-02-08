import "./App.css";
import LoginPage from "./pages/LoginPage";
import { createBrowserRouter, RouterProvider } from "react-router-dom";
import ManageProjects from "./pages/ManageProjects";
import CodeEditor from "./pages/CodeEditor";
import { ThemeProvider } from "@/components/theme-provider";
import { Toaster } from "@/components/ui/toaster";
import ProtectedRoutes from "./components/route/ProtectedRoute";

const router = createBrowserRouter([
  {
    path: "/",
    element: <LoginPage />,
  },
  {
    element: <ProtectedRoutes />,
    children: [
      {
        path: "/manageprojects",
        element: <ManageProjects />,
      },
      {
        path: "/codeeditor/:projectName",
        element: <CodeEditor />,
      },
    ],
  },
]);

function App() {
  return (
      <ThemeProvider defaultTheme="dark" storageKey="vite-ui-theme">
        <RouterProvider router={router} />
        <Toaster />
      </ThemeProvider>
  );
}

export default App;
