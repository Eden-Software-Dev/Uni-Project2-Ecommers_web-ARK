async function signIn() {
    const adminData = {
        username: document.getElementById("username").value,
        password: document.getElementById("password").value
    };

    const adminDataJson = JSON.stringify(adminData);
    const response = await fetch("AdminSignIn",
            {method: "POST",
                body: adminDataJson,
                header: {"Content-Type": "application/json"}
            }
    );

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success")
                    .then(() => {
                        window.location = "admin-dashboard.html";
                    });
        } else {
            swal("Warning", responseText.message, "warning");
        }
    }
}

async function signOut() {
    const response = await fetch("AdminSignOut");

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            window.location = "admin-sign-in.html";
        } else {
            window.location.reload();
        }
    }
}
