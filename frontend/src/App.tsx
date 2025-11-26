import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { KeycloakProvider } from "./context/KeycloakContext";
import GoGame from "./pages/GoGame";
import "./App.css";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
});

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <KeycloakProvider>
        <Router>
          <Routes>
            <Route path="/game/:gameId" element={<GoGame />} />
            <Route
              path="/"
              element={
                <div style={{ textAlign: "center", marginTop: "50px" }}>
                  <h1>Go Game</h1>
                  <p>Navigate to /game/:gameId to play</p>
                </div>
              }
            />
          </Routes>
        </Router>
      </KeycloakProvider>
    </QueryClientProvider>
  );
}

export default App;
