function togglePassword(id){
    let field = document.getElementById(id);
    if(field.type === "password"){
        field.type = "text";
    }
    else{
        field.type = "password";
    }
}

function showSection(id) {
    const sections = [
        "features-section",
        "how-it-works-section",
        "pricing-section",
        "about-section"
    ];

    // Hide all sections
    sections.forEach(function(sectionId) {
        const section = document.getElementById(sectionId);
        if (section) {
            section.style.display = "none";
        }
    });

    // Show the selected section
    const selectedSection = document.getElementById(id);
    if (selectedSection) {
        selectedSection.style.display = "block";
        // Scroll to the selected section
        selectedSection.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    }
}

function validateForm() {
    const password = document.getElementById("password");
    const confirmPassword = document.getElementById("confirmPassword");
    if (password && confirmPassword && password.value !== confirmPassword.value) {
        alert("Passwords do not match.");
        return false;
    }
    return true;
}

// Run after the page loads
document.addEventListener("DOMContentLoaded", function() {
    console.log("StudyTrack JavaScript loaded successfully!");

});
