const fileInput = document.getElementById("fileInput");
const fileDetails = document.getElementById("fileDetails");
const fileName = document.getElementById("fileName");
const fileSize = document.getElementById("fileSize");
const fileType = document.getElementById("fileType");

fileInput.addEventListener("change", function () {
    hideCompressionResults();
    
    const file = fileInput.files[0];

    if (file) {
        fileName.textContent = file.name;
        fileSize.textContent = "File Size: " + file.size.toLocaleString() + " bytes";
        fileType.textContent = "Type: " + (file.type || "Unknown");

        fileDetails.hidden = false;
    } else {
        fileDetails.hidden = true;
    }
});

function showCompressionResults(originalSize, compressedSize) {
    const results = document.getElementById("compressionResults");
    const status = document.getElementById("compressionStatus");
    const size = document.getElementById("compressedSize");
    const reductionText = document.getElementById("sizeReduction");

    const reduction = originalSize > 0
        ? ((originalSize - compressedSize) / originalSize) * 100
        : 0;

    status.textContent = "Compression Complete!";
    size.textContent = compressedSize.toLocaleString() + " bytes";
    reductionText.textContent = reduction.toFixed(1) + "%";

    results.hidden = false;
}

function hideCompressionResults() {
    document.getElementById("compressionResults").hidden = true;
}