const fileInput = document.getElementById("fileInput");
const fileDetails = document.getElementById("fileDetails");
const fileName = document.getElementById("fileName");
const fileSize = document.getElementById("fileSize");
const fileType = document.getElementById("fileType");
const compressButton = document.getElementById("compressButton"); 
const decompressButton = document.getElementById("decompressButton"); 
const downloadButton = document.getElementById("downloadButton");
const statusMessage = document.getElementById("statusMessage");
let processedFile = null;
let downloadFileName = "";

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


compressButton.addEventListener("click", async function() {
        const file = fileInput.files[0]; 
        if (file) {
            sendBackend("/compress", file, file.name + ".huff");
        }
});

decompressButton.addEventListener("click", async function() {
        const file = fileInput.files[0]; 
        if (file) {
            const restoredName = file.name.endsWith(".huff")
            ? file.name.slice(0, -5) // notes.txt.huff becomes notes.txt
            : file.name + ".txt";
            sendBackend("/decompress", file, restoredName);
        }
});

downloadButton.addEventListener("click", function() {
    if (!processedFile) return; //if no file has been successfully compressed/decompressed, then exit

    //temporary download link for processed file
    const link = document.createElement("a");
    link.href = URL.createObjectURL(processedFile);
    link.download = downloadFileName;
    link.click(); //triggers download when download button is clicked

    URL.revokeObjectURL(link.href); //clears out temporary link from memory
});

// Sends uploaded file to backend
async function sendBackend(route, file, outputName) {
    try {
        const response = await fetch("http://localhost:8080" + route, {
            method: "POST", body: file});

        if(!response.ok) {
            statusMessage.textContent = await response.text();
            return;
        }
        const blob = await response.blob(); //Binary large object aka blob
        processedFile = blob;
        downloadFileName = outputName;
        statusMessage.textContent = file.size + " bytes -> " + blob.size + " bytes (" + outputName + ")";

        if (route === "/compress") {
            showCompressionResults(file.size, blob.size);
        }
    } catch (error) {
        statusMessage.textContent = "Server error"
    }
}

function downloadBlob(blob, fileName){
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(url);
}
        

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
