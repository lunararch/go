import {BrowserRouter as Router, Route, Routes} from "react-router-dom";
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import {KeycloakProvider} from "./context/KeycloakContext";
import GoGame from "./pages/GoGame";
import {Box, Container, Typography} from "@mui/material";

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
            <Route
              path="/"
              element={
                  <Container maxWidth="md">
                      <Box
                          sx={{
                              display: 'flex',
                              flexDirection: 'column',
                              alignItems: 'center',
                              justifyContent: 'center',
                              minHeight: '100vh',
                              textAlign: 'center',
                          }}
                      >
                          <Typography variant="h2" gutterBottom>
                              Go Game
                          </Typography>
                          <Typography variant="body1" color="text.secondary">
                              Navigate to /game/:gameId to play
                          </Typography>
                      </Box>
                  </Container>
              }
            />
          </Routes>
        </Router>
      </KeycloakProvider>
    </QueryClientProvider>
  );
}

export default App;
