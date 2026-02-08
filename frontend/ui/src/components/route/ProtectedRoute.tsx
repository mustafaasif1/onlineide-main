import { useEffect, useState } from "react";
import { useNavigate, Outlet } from "react-router-dom";

const ProtectedRoutes = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [authenticated, setAuthenticated] = useState(false);

  const API_GATEWAY_URL = "http://localhost:8082";

  useEffect(() => {
    const checkAuth = async () => {
      try {
        const response = await fetch(`${API_GATEWAY_URL}/api/authenticated`, {
          method: "GET",
          mode: "cors",
        });
        const data = await response.json();

        console.log({data})
        console.log({response})

        if (data) {
          setAuthenticated(true);
        } else {
          console.log("You are not authenticated");
          navigate("/", { replace: true });
        }
      } catch (error) {
        console.error("Error checking authentication:", error);
        navigate("/", { replace: true });
      } finally {
        setLoading(false);
      }
    };

    checkAuth();
  }, []);

  if (loading) {
    return <div>Loading...</div>;
  }

  if (!authenticated) {
    return null;
  }

  return <Outlet />;
};

export default ProtectedRoutes;
