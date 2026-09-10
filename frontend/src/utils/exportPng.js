import html2canvas from "html2canvas";

export async function exporterElementPng(element, filename) {
  if (!element) return;

  const canvas = await html2canvas(element, {
    scale: 2,
    backgroundColor: "#ffffff",
    useCORS: true,
    logging: false,
  });

  const lien = document.createElement("a");
  lien.download = filename.endsWith(".png") ? filename : `${filename}.png`;
  lien.href = canvas.toDataURL("image/png");
  document.body.appendChild(lien);
  lien.click();
  lien.remove();
}
