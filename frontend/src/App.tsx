import {BrowserRouter as Router, Route, Routes} from "react-router-dom";
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import {KeycloakProvider} from "./context/KeycloakContext";
import GoGame from "./pages/GoGame";
import StandaloneStart from "./pages/StandaloneStart";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
        staleTime: 1000,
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
            <Route path="/play" element={<StandaloneStart />} />
            <Route path="/" element={<StandaloneStart />} />
          </Routes>
        </Router>
      </KeycloakProvider>
    </QueryClientProvider>
  );
}

export default App;
