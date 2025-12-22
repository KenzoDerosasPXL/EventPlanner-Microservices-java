# Stage 1: build the Angular app
FROM node:22-alpine AS build
WORKDIR /app

# Install dependencies
COPY package*.json ./
RUN npm ci


COPY . .
RUN npm run build

# Stage 2: serve with Nginx
FROM nginx:1.27-alpine
# Copy built app from Angular dist (note: EventPlanner + browser)
COPY --from=build /app/dist/EventPlanner/browser /usr/share/nginx/html

# Optional: custom nginx config for SPA routing
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
