function loadIndex() {
    showButtons();
    sesCartToDBCart();
    loadIndexCategory();
}

async function showButtons(){
    const response = await fetch("HasUser");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            document.getElementById("login").style.display = "none";
            document.getElementById("logout").style.display = "block";
        } else {
            document.getElementById("login").style.display = "block";
            document.getElementById("logout").style.display = "none";
        }
    }
}

async function sesCartToDBCart() {
    const response = await fetch("SesCartToDBCart");
    if (!response.ok) {
        swal("Error", "Something went wrong! Try again shortly", "error");
    }
}

async function logout() {
    const response = await fetch("Logout");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            window.location = "sign-in.html";
        } else {
            window.location.reload();
        }
    } else {
        swal("Error", "Logout Failed", "error");
    }
}

async function loadIndexCategory() {
    const response = await fetch("LoadIndexCategory");
    if (response.ok) {
        const responseText = await response.json();
        if (response.status) {
            const display_box = document.getElementById("display-box");
            display_box.innerHTML = "";
            responseText.categoryList.forEach(item => {
                display_box.innerHTML += `
                <div class="single-products-catagory clearfix col-lg-3">
                    <a href="shop.html?idc=${item.id}">
                    <img src="img//category-img//${item.id}//image.png" alt="">
                        <div class="hover-content">
                            <div class="line"></div>
                            <h4>${item.name}</h4>
                        </div>
                    </a>
                </div>`;
            });
        } else {
            swal("Error", "Somthing went wrong. Please try agin shortly.", "error");
        }
    } else {
        swal("Error", "Somthing went wrong. Please try agin shortly.", "error");
    }
}

