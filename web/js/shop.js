function shopLoad() {
    loadShopProducts();
    loadCategory();
}

async function loadCategory() {
    const searchParams = new URLSearchParams(window, location.search);
    let idc = "0";
    if (searchParams.has("idc")) {
        idc = searchParams.get("idc");
    }
    const response = await fetch("LoadCategory");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {

            //load Category
            const category_list = document.getElementById("category-list");
            const category_check_list = document.getElementById("category-checkbox-list");
            category_check_list.innerHTML = "";
            category_list.innerHTML = `<li ><a href="shop.html">All</a></li>`;
            responseText.categoryList.forEach(item => {
                if (idc === item.id) {
                    category_list.innerHTML += `<li class="active" ><a href="shop.html?idc=${item.id}">${item.name}</a></li>`;

                } else {
                    category_list.innerHTML += `<li><a href="shop.html?idc=${item.id}">${item.name}</a></li>`;
                }
                category_check_list.innerHTML += `
                    <div class="form-check">
                        <input class="form-check-input" type="checkbox" name="checkCategory" value="${item.id}">
                        <label class="form-check-label">${item.name}</label>
                    </div>`;
            });

        } else {
            swal("ERROR", "Something went wrong. Please try again shortly.", "error");
        }
    } else {
        swal("Error", "Something went wrong. Please try again.", "error");
    }
}

async function loadShopProducts() {
    const searchParams = new URLSearchParams(window.location.search);
    let idc = "0";
    if (searchParams.has("idc")) {
        idc = searchParams.get("idc");
    } else {
        idc = "0";
    }
    const response = await fetch("LoadShopProducts?idc=" + idc);

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {

            //loadProducts
            const product_area = document.getElementById("product-area");
            product_area.innerHTML = "";
            responseText.productList.forEach(item => {
                if (idc === "0") {//All products
                    product_area.innerHTML += `
                    <!-- Single Product Area -->
                    <div class="col-12 col-sm-6 col-xl-4">
                        <div class="single-product-wrapper">
                            <!-- Product Image -->
                            <div class="product-img"  onclick="viewInSingle(${item.id});">
                                <img src="img/product-img/${item.id}/image1.png" alt="">
                            </div>

                            <!-- Product Description -->
                            <div class="product-description d-flex align-items-center justify-content-between">
                                <!-- Product Meta Data -->
                                <div class="product-meta-data">
                                    <div class="line"></div>
                                    <p class="product-price">Rs.${new Intl.NumberFormat(
                            "en-US", {minimumFractionDigits: 2}).format(item.price)}</p>
                                    <a href="single-product.html?id=${item.id}">
                                        <h6>${item.title}</h6>
                                    </a>
                                </div>
                                <!-- Ratings & Cart -->
                                <div class="ratings-cart text-right" >
                                    <button  class="cart btn btn-outline-warning" data-id="${item.id}" onclick="addToCart(this,1);">
                                        <a data-toggle="tooltip" data-placement="left" title="Add to Cart"><img src="img/core-img/cart.png" ></a>
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                `;
                } else {//base on Category
                    product_area.innerHTML += `
                    <!-- Single Product Area -->
                    <div class="col-12 col-sm-6 col-xl-4" >
                        <div class="single-product-wrapper">
                            <!-- Product Image -->
                            <div class="product-img" onclick="viewInSingle(${item.product.id});">
                                <img src="img/product-img/${item.product.id}/image1.png" alt="">
                            </div>

                            <!-- Product Description -->
                            <div class="product-description d-flex align-items-center justify-content-between">
                                <!-- Product Meta Data -->
                                <div class="product-meta-data">
                                    <div class="line"></div>
                                    <p class="product-price">Rs.${new Intl.NumberFormat(
                            "en-US", {minimumFractionDigits: 2}).format(item.product.price)}</p>
                                    <a href="single-product.html?id=${item.product.id}">
                                        <h6>${item.product.title}</h6>
                                    </a>
                                </div>
                                <!-- Ratings & Cart -->
                                <div class="ratings-cart text-right">
                                    <button  class="cart btn btn-outline-warning" data-id="${item.product.id}" onclick="addToCart(this,1);">
                                        <a data-toggle="tooltip" data-placement="left" title="Add to Cart"><img src="img/core-img/cart.png" ></a>
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                `;
                }
            });

        } else {
            swal("ERROR", responseText.message, "error");

        }
    } else {
        swal("Error", "Something went wrong. Please try again.", "error");
    }
}


let pageCount = document.getElementById("page-count").value;
let pagination_button = document.getElementById("pagination-button");
let current_page = 0;

async function advancedSearch(firstResult) {
    const checkedCategory = document.querySelectorAll('input[name="checkCategory"]:checked');
    const selected_category = Array.from(checkedCategory).map(checkbox => checkbox.value);
    const price_range = document.getElementById("price-range").innerHTML;
    const sortBy = document.getElementById("sort-by").value;

    const data = {
        firstResult: firstResult,
        selectedCategory: selected_category,
        priceRange: price_range,
        pageCount: pageCount,
        sortBy: sortBy
    };

    const response = await fetch("AdvancedSearch", {
        method: "POST",
        body: JSON.stringify(data),
        header: {"Content-Type": "application/json"}
    });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {

            //load Advanced search products
            loadSearchProducts(responseText);
        } else {
            swal("Error",responseText.message,"error");
        }
    } else {
    }
}

function loadSearchProducts(responseText) {

    const product_area = document.getElementById("product-area");
    product_area.innerHTML = "";
    responseText.productList.forEach(item => {
        product_area.innerHTML += `
                    <!-- Single Product Area -->
                    <div class="col-12 col-sm-6 col-xl-4">
                        <div class="single-product-wrapper">
                            <!-- Product Image -->
                            <div class="product-img" onclick="viewInSingle(${item.id});">
                                <img src="img/product-img/${item.id}/image1.png" alt="">
                            </div>

                            <!-- Product Description -->
                            <div class="product-description d-flex align-items-center justify-content-between">
                                <!-- Product Meta Data -->
                                <div class="product-meta-data">
                                    <div class="line"></div>
                                    <p class="product-price">Rs.${new Intl.NumberFormat(
                "en-US", {minimumFractionDigits: 2}).format(item.price)}</p>
                                    <a href="single-product.html?id=${item.id}">
                                        <h6>${item.title}</h6>
                                    </a>
                                </div>
                                <!-- Ratings & Cart -->
                                <div class="ratings-cart text-right">
                                    <button  class="cart btn btn-outline-warning" data-id="${item.id}" onclick="addToCart(this,1);">
                                        <a data-toggle="tooltip" data-placement="left" title="Add to Cart"><img src="img/core-img/cart.png" ></a>
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div >
                `;
    });
    
    
    let pagination_container = document.getElementById("pagination-container");
    pagination_container.innerHTML = "";
    let all_product_count = responseText.allProductCount;
    document.getElementById("all-count").innerHTML = all_product_count;
    
    let product_per_page = 12;
    if (pageCount === 1) {
        product_per_page = 12;
    }else if (pageCount === 2) {
        product_per_page = 24;
    }else if (pageCount === 3) {
        product_per_page = 48;
    }
    
    let pages = Math.ceil(all_product_count / product_per_page);
    
    for (let i = 0; i < pages; i++) {
        let pagination_button_clone = pagination_button.cloneNode(true);
        pagination_button_clone.querySelector("#pageid").innerHTML = i + 1;
        pagination_button_clone.addEventListener(
                "click", (e) => {
            current_page = i;
            
            searchProduct(i * product_per_page);
            e.preventDefault();
        });

        if (i === Number(current_page)) {
            pagination_button_clone.className = "page-item active";
        } else {
            pagination_button_clone.className = "page-item";
        }
        pagination_container.appendChild(pagination_button_clone);
    }
}

function viewInSingle(id){
    window.location = "single-product.html?id="+id;
}