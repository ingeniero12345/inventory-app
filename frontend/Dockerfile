# ── Stage 1: Build ─────────────────────────────────────────────────────────
FROM node:20-alpine AS builder
WORKDIR /app

# Install Quasar CLI + Python (for post-build preload injection)
RUN npm install -g @quasar/cli && apk add --no-cache python3

# Cache dependencies
COPY package.json package-lock.json .npmrc ./
RUN npm ci

# Copy source and build
COPY . .
RUN quasar build

# Post-build: inject preload tags to eliminate render-blocking CSS cascade
RUN python3 scripts/inject-preloads.py

# ── Stage 2: Serve with Nginx ───────────────────────────────────────────────
FROM nginx:1.25-alpine
COPY --from=builder /app/dist/spa /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=5s \
  CMD wget -qO- http://localhost/index.html || exit 1

CMD ["nginx", "-g", "daemon off;"]
