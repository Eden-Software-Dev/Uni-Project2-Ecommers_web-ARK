async function loadSingleProduct() {
    const searchParam = new URLSearchParams(window.location.search);
    if (searchParam.has("id")) {
        const productId = searchParam.get("id");
        const response = await fetch("LoadSingleProduct?id=" + productId);
        if (response.ok) {
            const responseText = await response.json();
            if (responseText.status) {
                //product details 
                document.getElementById("page-title").innerHTML = "ARK | " + responseText.product.title;
                document.getElementById("map-title").innerHTML = responseText.product.title;
                document.getElementById("product-price").innerHTML = "Rs. " + new Intl.NumberFormat(
                        "en-US", {minimumFractionDigits: 2}).format(responseText.product.price);
                document.getElementById("product-title").innerHTML = responseText.product.title;
                document.getElementById("product-author").innerHTML = responseText.product.author;

                const stock_qty = document.getElementById("product-qty");
                const stock_color = document.getElementById("product-stock-color");
                const stock_text = document.getElementById("product-stock-text");
                if (responseText.product.qty > 0) {
                    stock_color.classList.add("text-success");
                    stock_qty.innerHTML = responseText.product.qty;
                } else {
                    stock_qty.innerHTML = 0;
                    stock_qty.classList.add("text-danger");
                    stock_text.innerHTML = "Out of Stock";
                    stock_text.classList.add("text-danger");
                    stock_color.classList.add("text-danger");
                }


                document.getElementById("product-language").innerHTML = responseText.product.language_id.name;
                document.getElementById("book-no").innerHTML = "#00"+responseText.product.id;
                document.getElementById("addToCartBtn").dataset.id = responseText.product.id;
                document.getElementById("product-description").innerHTML = responseText.product.description;

                const category_area = document.getElementById("category-area");
                category_area.innerHTML = ""; 

                responseText.categoryList.forEach(item => {
                    const categorySpan = document.createElement("span");
                    categorySpan.className = "text-warning";
                    categorySpan.textContent = item.category.name;

                    category_area.appendChild(categorySpan);
                    category_area.append(", "); 
                });

                //product images
                setProductImages(responseText.product.id);

            } else {
                if (responseText.message === "404") {
                    window.location = "404.html";
                }
            }
        }

    }
}

function setProductImages(id) {
    document.getElementById("big_img1").src = "img\\product-img\\" + id + "\\image1.png";
    document.getElementById("big_img2").src = "img\\product-img\\" + id + "\\image2.png";
    document.getElementById("big_img3").src = "img\\product-img\\" + id + "\\image3.png";
    document.getElementById("big_img4").src = "img\\product-img\\" + id + "\\image4.png";

    document.getElementById("sm_img").innerHTML = `<li class="active" data-target="#product_details_slider" data-slide-to="0" style="
                                            background-image: url(img/product-img/${id}//image1.png);
                                            "></li>
                                        <li data-target="#product_details_slider" data-slide-to="1" style="
                                            background-image: url(img/product-img/${id}//image2.png);
                                            "></li>
                                        <li data-target="#product_details_slider" data-slide-to="2" style="
                                            background-image: url(img/product-img/${id}//image3.png);
                                            "></li>
                                        <li data-target="#product_details_slider" data-slide-to="3" style="
                                            background-image: url(img/product-img/${id}//image4.png);
                                            "></li>`;
    

    document.getElementById("preview_img1").href = "img\\product-img\\" + id + "\\image1.png";
    document.getElementById("preview_img2").href = "img\\product-img\\" + id + "\\image2.png";
    document.getElementById("preview_img3").href = "img\\product-img\\" + id + "\\image3.png";
    document.getElementById("preview_img4").href = "img\\product-img\\" + id + "\\image4.png";
}