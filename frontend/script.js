const fileInput = document.getElementById("fileInput");
const fileDetails = document.getElementById("fileDetails");
const fileName = document.getElementById("fileName");
const fileSize = document.getElementById("fileSize");
const fileType = document.getElementById("fileType");

fileInput.addEventListener("change", function () {
    const file = fileInput.files[0];

    if (file) {
        fileName.textContent = file.name;
        fileSize.textContent = "File Size " + file.size + " bytes";
        fileType.textContent = "Type " + (file.type || "Unknown");

        fileDetails.hidden = false;
    } else {
        fileDetails.hidden = true;
    }
});