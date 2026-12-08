"use strict";
const config = window.DOWNLOAD_CONFIG;
document.querySelectorAll("[data-brand]").forEach(node => { node.textContent = config.brandName; });
document.querySelector(".brand").setAttribute("aria-label", config.brandName);
document.querySelector(".brand-logo img").alt = `${config.brandName} · Abogados Penalistas`;
document.title = `Calculadora de plazos procesales · ${config.brandName}`;
const download = document.getElementById("download");
if (config.apkUrl) {
  download.href = config.apkUrl;
  if (config.appName) download.download = `${config.appName}.apk`;
  download.setAttribute("aria-disabled", "false");
  document.getElementById("download-status").textContent = "Descarga gratuita y directa.";
}
if (config.publicPageUrl) {
  const qr = document.getElementById("qr");
  qr.src = "qr.png";
  qr.hidden = false;
  document.getElementById("qr-pending").hidden = true;
  const link = document.getElementById("public-url");
  link.href = config.publicPageUrl;
  link.textContent = config.publicPageUrl;
  link.hidden = false;
  const canonical = document.createElement("link");
  canonical.rel = "canonical";
  canonical.href = config.publicPageUrl;
  document.head.appendChild(canonical);
}
