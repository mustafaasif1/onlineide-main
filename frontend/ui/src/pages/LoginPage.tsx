import { Button } from '@/components/ui/button';
import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

function LoginPage() {
  const navigate = useNavigate();

  const API_GATEWAY_URL = "http://localhost:8082";

  useEffect(() => {
    console.log("Test test test")
    const checkAuth = async () => {
      try {
        const response = await fetch(`${API_GATEWAY_URL}/api/authenticated`, {
          method: "GET",
          mode: "cors",
        });
        const data = await response.json();

        if (!data) {
          console.log("You are not authenticated");
          navigate("/", { replace: true });
        } else {
          navigate("/manageprojects");
        }
      } catch (error) {
        console.error("Error checking authentication:", error);
        navigate("/", { replace: true });
      }
    };

    checkAuth();
  }, []);

  const handleLogin = async () => {
    try {
      const response = await fetch(`${API_GATEWAY_URL}/api/authenticated`, {
        method: "GET",
        mode: "cors",
      });
      const data = await response.json();

      if (data) {
        navigate("/manageprojects");
      } else {
        window.location.href = `${API_GATEWAY_URL}/login`;
        console.log("You are not authenticated");
      }
    } catch (error) {
      window.location.href = `${API_GATEWAY_URL}/login`;
      console.error("An error occurred:", error);
    }
  };

  return (
    <div className="flex justify-center items-center h-screen flex-col">
      <div>
        <h1 className="text-3xl font-bold mb-4 text-center">Welcome to the Online IDE</h1>
        <p className="text-center mb-6">A project for Advanced Topics of Software Engineering (TUM)</p>
        <Button className="w-full" onClick={handleLogin}>
          Login with Gitlab LRZ
        </Button>
      </div>
    </div>
  );
}

export default LoginPage;
