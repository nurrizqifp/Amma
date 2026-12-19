const statusText = document.getElementById("status");
const link = document.getElementById("download");
const label = document.getElementById("label");
const releases = "https://github.com/nurrizqifp/Amma/releases";
link.removeAttribute("href");
link.setAttribute("aria-disabled", "true");
label.textContent = "Menyiapkan APK...";

async function downloadLatest() {
  const response = await fetch("https://api.github.com/repos/nurrizqifp/Amma/releases/latest", {
    cache: "no-cache",
    signal: AbortSignal.timeout(10000)
  });
  if (!response.ok) throw new Error("Rilis tidak tersedia");

  const release = await response.json();
  const tag = release.tag_name;
  if (!/^v[0-9]+\.[0-9]+\.[0-9]+$/.test(tag)) throw new Error("Tag tidak valid");

  const name = `Amma-${tag}.apk`;
  if (!release.assets.some(asset => asset.name === name && asset.state === "uploaded")) {
    throw new Error("APK belum tersedia");
  }

  link.href = `${releases}/download/${tag}/${name}`;
  label.textContent = "Unduh ulang";
  statusText.textContent = "Unduhan belum berjalan?";
  link.removeAttribute("aria-disabled");
  window.location.replace(link.href);
}

downloadLatest().catch(() => {
  link.href = releases + "/latest";
  label.textContent = "Buka rilis terbaru";
  link.removeAttribute("aria-disabled");
  statusText.textContent = "Unduhan otomatis belum berhasil.";
});
