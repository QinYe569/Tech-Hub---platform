function base64ToBytes(base64) {
  const clean = String(base64 || '').replace(/[\r\n\s]/g, '')
  const binary = window.atob(clean)
  const bytes = new Uint8Array(binary.length)
  for (let i = 0; i < binary.length; i += 1) {
    bytes[i] = binary.charCodeAt(i)
  }
  return bytes
}

export function downloadBase64File(base64, fileName, contentType = 'application/octet-stream') {
  if (!base64) return false
  const bytes = base64ToBytes(base64)
  const blob = new Blob([bytes], { type: contentType })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = fileName || 'download.pdf'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  return true
}
