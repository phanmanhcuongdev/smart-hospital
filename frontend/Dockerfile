FROM node:22.14.0-alpine AS builder
WORKDIR /workspace

COPY frontend/package.json frontend/package-lock.json* ./
RUN npm ci || npm install

COPY frontend/ .
RUN npm run build

FROM nginx:1.27.4-alpine AS runtime
RUN rm -rf /usr/share/nginx/html/*
COPY --from=builder /workspace/dist /usr/share/nginx/html
COPY nginx/nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
