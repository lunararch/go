FROM node:20-alpine AS build
WORKDIR /app

# Accept ALL build arguments for Vite environment variables
ARG VITE_AUTH_URL=/auth
ARG VITE_AUTH_REALM=boardgame-realm
ARG VITE_AUTH_CLIENT=boardgame-frontend
ARG VITE_GO_SERVICE=/api/go_game
ARG VITE_REDIRECT_URI

# Set as environment variables for Vite build
ENV VITE_AUTH_URL=${VITE_AUTH_URL}
ENV VITE_AUTH_REALM=${VITE_AUTH_REALM}
ENV VITE_AUTH_CLIENT=${VITE_AUTH_CLIENT}
ENV VITE_GO_SERVICE=${VITE_GO_SERVICE}
ENV VITE_REDIRECT_URI=${VITE_REDIRECT_URI}

# Copy package files
COPY package.json package-lock.json ./

# Install dependencies
RUN npm ci

# Copy source files
COPY . .

# Build the application
RUN npm run build

FROM nginx:alpine
WORKDIR /usr/share/nginx/html

RUN rm -rf ./*

COPY --from=build /app/dist .
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:80/health || exit 1

CMD ["nginx", "-g", "daemon off;"]
