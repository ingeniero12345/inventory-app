# ── Stage 1: Build ─────────────────────────────────────────────────────────
FROM node:20-alpine AS builder
WORKDIR /app

# Install Quasar CLI globally
RUN npm install -g @quasar/cli

# Copy dependency manifests first (layer cache)
COPY package.json package-lock.json .npmrc ./

# Install dependencies (legacy-peer-deps comes from .npmrc)
RUN npm ci

# Copy source and build
COPY . .
RUN quasar build

# ── Stage 2: Serve with Nginx ───────────────────────────────────────────────
FROM nginx:1.25-alpine
COPY --from=builder /app/dist/spa /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=5s \
  CMD wget -qO- http://localhost/index.html || exit 1

CMD ["nginx", "-g", "daemon off;"]
