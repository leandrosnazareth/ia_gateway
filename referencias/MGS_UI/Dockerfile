FROM nginx:stable-alpine
LABEL org.opencontainers.image.title="MGS UI"
ARG PASTA=demo
COPY ${PASTA}/ /usr/share/nginx/html/
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=5s --start-period=5s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1/ || exit 1
