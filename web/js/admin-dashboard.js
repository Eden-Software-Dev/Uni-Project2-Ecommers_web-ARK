// Sales Chart
const ctx = document.getElementById('salesChart').getContext('2d');
new Chart(ctx, {
    type: 'line',
    data: {
        labels: ['Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
        datasets: [{
                label: 'Sales',
                data: [50, 20, 300, 200, 500, 200, 300, 150, 500],
                borderColor: 'rgba(54, 162, 235, 1)',
                backgroundColor: 'rgba(54, 162, 235, 0.2)',
                fill: true,
                tension: 0.4
            }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: {display: false}
        },
        scales: {
            y: {beginAtZero: true}
        }
    }
});


function dashboardLoad() {
    loadInfoBox();
    loadUsers();
    loadProducts();
}

async function loadInfoBox(){
    const response = await fetch("LoadInfoBox");
    if (response.ok) {
        const responseText = await response.json();
        document.getElementById("newUserCount").innerHTML = responseText.newUserCount;
        document.getElementById("allUserCount").innerHTML = responseText.allUserCount;
        document.getElementById("pendingOrderCount").innerHTML = responseText.pendingOrderCount;
        document.getElementById("todaySale").innerHTML = "Rs. "+ new Intl.NumberFormat(
                            "en-US", {minimumFractionDigits: 2}).format((responseText.todaySale));
    }
}

async function loadUsers() {
    const response = await fetch("AdminLoadUsers", {method: "POST"});
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            const user_container = document.getElementById("userTable");
            user_container.innerHTML = "";
            responseText.userList.forEach(item => {
                if (item.user_status.status === "Active") {
                    user_container.innerHTML += `
                                    <tr>
                                        <td>${item.id}</td>
                                        <td>${item.first_name + " " + item.last_name}</td>
                                        <td>${item.email}</td>
                                        <td>${item.reg_date}</td>
                                        <td><span class="badge col-8 bg-success text-light">Active</span></td>
                                        <td><button class="btn col-10 btn-danger btn-sm" onclick="deactivateUser(${item.id})">Deactivate</button></td>
                                    </tr>
                `;
                } else {
                    user_container.innerHTML += `
                                    <tr>
                                        <td>${item.id}</td>
                                        <td>${item.first_name + " " + item.last_name}</td>
                                        <td>${item.email}</td>
                                        <td>${item.reg_date}</td>
                                        <td><span class="badge col-8 bg-danger text-light">Deactive</span></td>
                                        <td><button class="btn col-10 btn-success btn-sm" onclick="activateUser(${item.id})">Activate</button></td>
                                    </tr>
                `;
                }
            });
        } else {
            if (responseText.message === 405) {
                window.location = "admin-sign-in.html";
            }
        }
    }
}

function deactivateUser(id) {

    swal({
        title: "Are you sure?",
        text: "Do you wat to Deactivate this User?",
        icon: "warning",
        buttons: true,
        dangerMode: true
    })
            .then((willDeactivate) => {
                if (willDeactivate) {
                    UserDeactive(id);
                }
            }
            );

}

async function UserDeactive(userId) {

    const response = await fetch("DeactivateUser?id=" + userId);
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success").then(() => {
                loadUsers();
            });
        } else {
            swal("Error", responseText.message, "error")
        }
    }
}

function activateUser(id) {

    swal({
        title: "Are you sure?",
        text: "Do you wat to activate this User?",
        icon: "warning",
        buttons: true,
        dangerMode: true
    })
            .then((willActivate) => {
                if (willActivate) {
                    userActive(id);
                }
            }
            );

}

async function userActive(userId) {

    const response = await fetch("ActivateUser?id=" + userId);
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success").then(() => {
                loadUsers();
            });
        } else {
            swal("Error", responseText.message, "error")
        }
    }
}


async function loadProducts() {
    const response = await fetch("AdminLoadProducts");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            let productTable = document.getElementById("productTable");
            productTable.innerHTML = "";
            responseText.productList.forEach(item => {
                let categories = "";
                item.category.forEach(cat => {
                    categories += `<span class="badge bg-warning text-dark">${cat.name}</span> `;
                });
                if (item.product.productStatus.status === "Active") {
                    productTable.innerHTML += `<tr>
                                        <td>${item.product.id}</td>
                                        <td>${item.product.title}</td>
                                        <td>${categories}</td>
                                        <td>${"Rs. " + new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format((item.product.price))}</td>
                                        <td><span class="badge col-8 bg-success text-light">Active</span></td>
                                        <td>
                                            <button class="btn col-10 btn-danger btn-sm" onclick="deactivateProduct(${item.product.id})">Deactivate</button>
                                        </td>
                                        <td>
                                            <button class="btn btn-danger bi bi-trash" onclick="deleteProduct(${item.product.id})"></button>
                                        </td>
                                    </tr>`;
                } else {
                    productTable.innerHTML += `<tr>
                                        <td>${item.product.id}</td>
                                        <td>${item.product.title}</td>
                                        <td>${categories}</td>
                                        <td>${"Rs. " + new Intl.NumberFormat(
                            "en-US", {minimumFractionDigits: 2}).format((item.product.price))}</td>
                                        <td><span class="badge col-8 bg-danger text-light">Deactive</span></td>
                                        <td>
                                            <button class="btn col-10 btn-success btn-sm" onclick="activateProduct(${item.product.id})">Activate</button>
                                        </td>
                                        <td>
                                            <button class="btn btn-danger bi bi-trash" onclick="deleteProduct(${item.product.id})"></button>
                                        </td>
                                    </tr>`;
                }
            });
        } else {
            if (responseText.message === 405) {
                window.location = "admin-sign-in.html";
            }
        }
    }
}


function deactivateProduct(id) {
    swal({
        title: "Are you sure?",
        text: "Do you wat to Deactivate this Product?",
        icon: "warning",
        buttons: true,
        dangerMode: true
    })
            .then((willDeactivate) => {
                if (willDeactivate) {
                    productDeactive(id);
                }
            }
            );

}
async function productDeactive(productId) {

    const response = await fetch("DeactivateProduct?id=" + productId);
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success").then(() => {
                loadProducts();
            });
        } else {
            swal("Error", responseText.message, "error")
        }
    }
}

function activateProduct(id) {
    swal({
        title: "Are you sure?",
        text: "Do you wat to Activate this Product?",
        icon: "warning",
        buttons: true,
        dangerMode: true
    })
            .then((willActivate) => {
                if (willActivate) {
                    productActive(id);
                }
            }
            );

}
async function productActive(productId) {

    const response = await fetch("ActivateProduct?id=" + productId);
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success").then(() => {
                loadProducts();
            });
        } else {
            swal("Error", responseText.message, "error")
        }
    }
}


function deleteProduct(id) {
    swal({
        title: "Are you sure?",
        text: "Do you wat to Delete this Product?",
        icon: "warning",
        buttons: true,
        dangerMode: true
    })
            .then((willDelete) => {
                productDelete(id);
            }
            );
}

async function productDelete(productId) {
    const response = await fetch("DeleteProduct?id=" + productId);
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success").then(() => {
                loadProducts();
            });
        } else {
            swal("Error", responseText.message, "error")
        }
    }
}