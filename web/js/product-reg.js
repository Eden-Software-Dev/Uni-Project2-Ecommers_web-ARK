const form = document.getElementById("bookForm");
const categorySelector = document.getElementById("categorySelector");
const selectedCategoriesDiv = document.getElementById("selectedCategories");

let selectedCategories = [];

categorySelector.addEventListener("change", function () {
    const value = this.value;                                   
    const name = this.options[this.selectedIndex].text;        

    if (value && !selectedCategories.some(c => c.value === value)) {
        selectedCategories.push({value, name});                
        renderSelectedCategories();
    }

    this.selectedIndex = 0;  
});

function renderSelectedCategories() {
    selectedCategoriesDiv.innerHTML = "";

    selectedCategories.forEach(cat => {
        const tag = document.createElement("div");
        tag.className = "tag";
        tag.innerHTML = `
      ${cat.name}
      <button type="button"
              class="remove-btn"
              data-value="${cat.value}">&times;</button>
    `;
        selectedCategoriesDiv.appendChild(tag);
    });

    // wire up the little “×” buttons
    document.querySelectorAll(".remove-btn").forEach(btn => {
        btn.addEventListener("click", function () {
            const val = this.dataset.value;
            selectedCategories = selectedCategories.filter(c => c.value !== val);
            renderSelectedCategories();
        });
    });
}


async function loadOptions() {
    const response = await fetch(
            "LoadOptions");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            loadSelect("categorySelector", responseText.categoryList);
            loadSelect("languageSelector", responseText.languageList);
        } else {
            alert("Failed to load data!");
        }
    }
}

function loadSelect(selectId, list) {
    const select = document.getElementById(selectId);
    select.length = 1;
    list.forEach(item => {
        const option = document.createElement("option");
        option.value = item.id;
        option.innerHTML = item.name;
        select.appendChild(option);
    });
}

async function registerProduct() {
    const form = new FormData();
    const categories = selectedCategories.map(c => c.value).join(",");
    form.append("title", document.getElementById("title").value);
    form.append("author", document.getElementById("author").value);
    form.append("price", document.getElementById("price").value);
    form.append("qty", document.getElementById("quantity").value);
    form.append("description", document.getElementById("description").value);
    form.append("categories", categories);
    form.append("language", document.getElementById("languageSelector").value);
    form.append("image1", document.getElementById("productImages").files[0]);
    form.append("image2", document.getElementById("productImages").files[1]);
    form.append("image3", document.getElementById("productImages").files[2]);
    form.append("image4", document.getElementById("productImages").files[3]);
    const response = await fetch("ProductRegister", {
        method: "POST",
        body: form
    });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success",responseText.message,"success").then(()=>{
                window.location.reload();
            });
            
        }else{
            swal("Warning",responseText.message,"warning");
        }
    }
}