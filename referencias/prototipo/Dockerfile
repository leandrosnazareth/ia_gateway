FROM nginx:stable-alpine

LABEL org.opencontainers.image.title="MGS AI" \
      org.opencontainers.image.description="Protótipo interativo do navegador corporativo MGS AI"

COPY dist/ /usr/share/nginx/html/

EXPOSE 80
HEALTHCHECK --interval=30s --timeout=5s --start-period=5s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1/ || exit 1
