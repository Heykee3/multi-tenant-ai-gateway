FROM node:22-alpine AS builder
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .

ARG VITE_APP_TITLE=AI Gateway SaaS
ARG VITE_API_BASE_URL=/api
ARG VITE_OPENAPI_BASE_URL=/openapi/v1
ARG VITE_USE_MOCK=false

ENV VITE_APP_TITLE=${VITE_APP_TITLE}
ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}
ENV VITE_OPENAPI_BASE_URL=${VITE_OPENAPI_BASE_URL}
ENV VITE_USE_MOCK=${VITE_USE_MOCK}

RUN npm run build

FROM nginx:1.27-alpine
COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 80
