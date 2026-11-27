
"use strict";

document.addEventListener("DOMContentLoaded", () => {

    // ELEMENTS
    const universityInput =
        document.getElementById("admUniversity");

    const departmentSelect =
        document.getElementById("admDepartment");

    const equipmentList =
        document.getElementById("admEquipmentList");

    const equipmentCount =
        document.getElementById("admEquipmentCount");

    const form =
        document.getElementById("admEquipmentForm");

    const fieldset =
        document.getElementById("admEquipmentFields");

    const formLockHint =
        document.getElementById("admFormLockHint");

    const submitButton =
        document.getElementById("admSubmitButton");

    const photoInput =
        document.getElementById("admPhoto");

    const dropzone =
        document.getElementById("admDropzone");

    const dropTitle =
        document.getElementById("admDropTitle");

    const preview =
        document.getElementById("admImagePreview");

    const feedback =
        document.getElementById("admFeedback");

    // REGISTERED UNIVERSITIES
    const departmentsByUniversity = {
        "Isparta Uygulamalı Bilimler Üniversitesi": [
            "Bilgisayar Mühendisliği",
            "Elektrik-Elektronik Mühendisliği",
            "Makine Mühendisliği",
            "İnşaat Mühendisliği"
        ],

        "Süleyman Demirel Üniversitesi": [
            "Bilgisayar Mühendisliği",
            "Endüstri Mühendisliği",
            "Mimarlık",
            "İşletme"
        ]
    };

    // INITIAL DEMO INVENTORY
    // Original equipment image paths are preserved.
    const seed = [
        {
            id: "demo-rpi",
            university:
                "Isparta Uygulamalı Bilimler Üniversitesi",
            department: "Bilgisayar Mühendisliği",
            name: "Raspberry Pi 5",
            model: "8GB",
            stock: 5,
            image: "/images/Raspberry_Pi_5.jpeg"
        },
        {
            id: "demo-arduino",
            university:
                "Isparta Uygulamalı Bilimler Üniversitesi",
            department: "Bilgisayar Mühendisliği",
            name: "Arduino Uno",
            model: "R3",
            stock: 8,
            image: "/images/Arduino_Uno.jpeg"
        },
        {
            id: "demo-osc",
            university:
                "Isparta Uygulamalı Bilimler Üniversitesi",
            department:
                "Elektrik-Elektronik Mühendisliği",
            name: "Osiloskop",
            model: "Standart",
            stock: 2,
            image: "/images/Osiloskop.jpeg"
        },
        {
            id: "demo-printer",
            university:
                "Isparta Uygulamalı Bilimler Üniversitesi",
            department: "Makine Mühendisliği",
            name: "3D Yazıcı",
            model: "Standart",
            stock: 1,
            image: "/images/3D_Yazıcı.jpeg"
        },
        {
            id: "demo-sdu-arduino",
            university:
                "Süleyman Demirel Üniversitesi",
            department: "Bilgisayar Mühendisliği",
            name: "Arduino Uno",
            model: "R3",
            stock: 3,
            image: "/images/Arduino_Uno.jpeg"
        }
    ];

    const storageKey =
        "labzimmet.demo.admin-inventory.v1";

    const acceptedTypes = [
        "image/jpeg",
        "image/png",
        "image/webp"
    ];

    let selectedPhoto = null;
    let previewUrl = null;
    let saving = false;

    // TEXT HELPERS
    function clean(value) {
        return String(value ?? "")
            .trim()
            .replace(/\s+/g, " ");
    }

    function normalize(value) {
        return clean(value)
            .toLocaleLowerCase("tr-TR");
    }

    function make(tag, className = "", text = "") {
        const element = document.createElement(tag);

        if (className) {
            element.className = className;
        }

        element.textContent = text;

        return element;
    }

    // FEEDBACK
    function setMessage(message, isError = false) {
        feedback.textContent = message;
        feedback.classList.toggle(
            "is-error",
            isError
        );
    }

    // STORAGE
    function loadItems() {
        try {
            const saved = localStorage.getItem(storageKey);

            if (!saved) {
                return seed.map(item => ({ ...item }));
            }

            const data = JSON.parse(saved);

            if (!Array.isArray(data)) {
                return seed.map(item => ({ ...item }));
            }

            return data.filter(item =>
                item &&
                typeof item.id === "string" &&
                typeof item.university === "string" &&
                typeof item.department === "string" &&
                typeof item.name === "string" &&
                typeof item.model === "string" &&
                typeof item.image === "string" &&
                Number.isInteger(item.stock) &&
                item.stock >= 0
            );

        } catch (error) {
            return seed.map(item => ({ ...item }));
        }
    }

    let items = loadItems();

    function saveItems(nextItems) {
        try {
            localStorage.setItem(
                storageKey,
                JSON.stringify(nextItems)
            );

            items = nextItems;
            return true;

        } catch (error) {
            setMessage(
                "Demo verileri kaydedilemedi. " +
                "Tarayıcı depolama alanını kontrol edin.",
                true
            );

            return false;
        }
    }

    // UNIVERSITY AND DEPARTMENT
    function currentUniversity() {
        const value = normalize(universityInput.value);

        return Object.keys(departmentsByUniversity)
            .find(name => normalize(name) === value)
            || null;
    }

    function currentContext() {
        const university = currentUniversity();
        const department = departmentSelect.value;

        if (!university || !department) {
            return null;
        }

        const validDepartments = [
            ...departmentsByUniversity[university],
            "Diğer"
        ];

        if (!validDepartments.includes(department)) {
            return null;
        }

        return { university, department };
    }

    // FORM LOCK STATE
    function updateFormState() {
        const enabled = Boolean(currentContext());

        fieldset.disabled = !enabled;
        formLockHint.hidden = enabled;

        dropzone.classList.toggle(
            "is-disabled",
            !enabled
        );

        dropzone.setAttribute(
            "aria-disabled",
            String(!enabled)
        );

        dropzone.tabIndex = enabled ? 0 : -1;
    }

    function updateDepartmentOptions() {
        const university = currentUniversity();

        departmentSelect.replaceChildren();

        departmentSelect.add(
            new Option(
                university
                    ? "Bölüm seçin"
                    : "Önce üniversite seçin",
                ""
            )
        );

        if (university) {
            [
                ...departmentsByUniversity[university],
                "Diğer"
            ].forEach(department => {
                departmentSelect.add(
                    new Option(department, department)
                );
            });
        }

        departmentSelect.disabled = !university;

        clearPhoto();
        form.reset();

        updateFormState();
        renderInventory();
        setMessage("");
    }

    // EMPTY STATE WITH ICON
    function createEmptyState(title, description) {
        const wrapper = make("div", "adm-empty");

        const icon = document.createElementNS(
            "http://www.w3.org/2000/svg",
            "svg"
        );

        icon.setAttribute("viewBox", "0 0 24 24");
        icon.setAttribute("fill", "none");
        icon.setAttribute("stroke", "currentColor");
        icon.setAttribute("stroke-width", "1.6");
        icon.setAttribute("aria-hidden", "true");

        const box = document.createElementNS(
            "http://www.w3.org/2000/svg",
            "rect"
        );

        box.setAttribute("x", "3");
        box.setAttribute("y", "7");
        box.setAttribute("width", "18");
        box.setAttribute("height", "14");
        box.setAttribute("rx", "2");

        const line = document.createElementNS(
            "http://www.w3.org/2000/svg",
            "path"
        );

        line.setAttribute(
            "d",
            "M3 12h18M8 7V4h8v3"
        );

        icon.append(box, line);

        wrapper.append(
            icon,
            make("h3", "", title),
            make("p", "", description)
        );

        return wrapper;
    }

    // RENDER INVENTORY
    function renderInventory() {
        const context = currentContext();

        equipmentList.replaceChildren();

        if (!context) {
            equipmentCount.textContent = "0 ekipman";

            equipmentList.append(
                createEmptyState(
                    "Çalışma alanı seçilmedi",
                    "Ekipmanları görmek için " +
                    "üniversite ve bölüm seçin."
                )
            );

            return;
        }

        const visible = items.filter(item =>
            item.university === context.university &&
            item.department === context.department
        );

        equipmentCount.textContent =
            `${visible.length} ekipman türü`;

        if (visible.length === 0) {
            equipmentList.append(
                createEmptyState(
                    "Henüz ekipman bulunmuyor",
                    "Bu bölüm için kayıtlı demo ekipman yok. " +
                    "Yeni ekipman ekleyebilirsiniz."
                )
            );

            return;
        }

        visible.forEach(item => {
            const row = make(
                "article",
                "adm-equipment-row"
            );

            const image = make(
                "img",
                "adm-item-image"
            );

            image.src = item.image;
            image.alt = item.name;
            image.loading = "lazy";

            const info = make("div");

            info.append(
                make("h3", "adm-item-name", item.name),
                make(
                    "p",
                    "adm-item-meta",
                    `${item.model} · Stok: ${item.stock}`
                )
            );

            const action = make(
                "div",
                "adm-stock-action"
            );

            const quantityInput = make("input");

            quantityInput.type = "number";
            quantityInput.min = "1";
            quantityInput.max = "100";
            quantityInput.step = "1";
            quantityInput.value = "1";

            quantityInput.setAttribute(
                "aria-label",
                `${item.name} için eklenecek adet`
            );

            const button = make(
                "button",
                "",
                "Stok Artır"
            );

            button.type = "button";
            button.dataset.stockId = item.id;

            action.append(quantityInput, button);

            row.append(image, info, action);

            equipmentList.append(row);
        });
    }

    universityInput.addEventListener(
        "input",
        updateDepartmentOptions
    );

    universityInput.addEventListener(
        "change",
        updateDepartmentOptions
    );

    departmentSelect.addEventListener(
        "change",
        () => {
            clearPhoto();
            form.reset();

            updateFormState();
            renderInventory();
            setMessage("");
        }
    );

    // INCREASE STOCK
    equipmentList.addEventListener("click", event => {
        const button = event.target.closest(
            "button[data-stock-id]"
        );

        if (!button) {
            return;
        }

        const row = button.closest(
            ".adm-equipment-row"
        );

        const quantityInput = row.querySelector(
            'input[type="number"]'
        );

        const quantity = Number(quantityInput.value);

        if (
            !Number.isInteger(quantity) ||
            quantity < 1 ||
            quantity > 100
        ) {
            setMessage(
                "Eklenecek adet 1 ile 100 arasında olmalıdır.",
                true
            );
            return;
        }

        const context = currentContext();

        const index = items.findIndex(item =>
            item.id === button.dataset.stockId &&
            context &&
            item.university === context.university &&
            item.department === context.department
        );

        if (index < 0) {
            return;
        }

        const next = items.map((item, i) =>
            i === index
                ? { ...item, stock: item.stock + quantity }
                : item
        );

        if (saveItems(next)) {
            renderInventory();

            setMessage(
                `${next[index].name}: ` +
                `${quantity} adet eklendi (demo).`
            );
        }
    });

    // PHOTO SELECTION
    function clearPhoto() {
        selectedPhoto = null;

        if (previewUrl) {
            URL.revokeObjectURL(previewUrl);
            previewUrl = null;
        }

        preview.hidden = true;
        preview.removeAttribute("src");

        dropTitle.textContent =
            "Fotoğraf seçin veya buraya sürükleyin";

        dropzone.classList.remove(
            "is-dragover"
        );
    }

    function selectPhoto(file) {
        clearPhoto();

        if (!file) {
            return;
        }

        if (
            !acceptedTypes.includes(file.type) ||
            file.size > 5 * 1024 * 1024 ||
            file.size === 0
        ) {
            setMessage(
                "JPG, PNG veya WebP biçiminde " +
                "en fazla 5 MB fotoğraf seçin.",
                true
            );
            return;
        }

        selectedPhoto = file;

        previewUrl = URL.createObjectURL(file);

        preview.src = previewUrl;
        preview.hidden = false;

        dropTitle.textContent = file.name;
        setMessage("");
    }

    photoInput.addEventListener("change", () => {
        selectPhoto(photoInput.files[0]);
    });

    // CUSTOM DROPZONE INTERACTION
    dropzone.addEventListener("click", () => {
        if (!fieldset.disabled) {
            photoInput.click();
        }
    });

    dropzone.addEventListener("keydown", event => {
        if (fieldset.disabled) {
            return;
        }

        if (
            event.key === "Enter" ||
            event.key === " "
        ) {
            event.preventDefault();
            photoInput.click();
        }
    });

    ["dragenter", "dragover"].forEach(type => {
        dropzone.addEventListener(type, event => {
            event.preventDefault();

            if (!fieldset.disabled) {
                dropzone.classList.add(
                    "is-dragover"
                );
            }
        });
    });

    dropzone.addEventListener("dragleave", event => {
        if (!dropzone.contains(event.relatedTarget)) {
            dropzone.classList.remove(
                "is-dragover"
            );
        }
    });

    dropzone.addEventListener("drop", event => {
        event.preventDefault();

        dropzone.classList.remove("is-dragover");

        if (fieldset.disabled) {
            return;
        }

        const file = event.dataTransfer?.files?.[0];

        selectPhoto(file);
    });

    // COMPRESS NEW DEMO PHOTOS ONLY
    function compressPhoto(file) {
        return new Promise((resolve, reject) => {

            if (
                !file ||
                !acceptedTypes.includes(file.type) ||
                file.size === 0 ||
                file.size > 5 * 1024 * 1024
            ) {
                reject(
                    new Error(
                        "Geçerli bir fotoğraf seçin."
                    )
                );
                return;
            }

            const url = URL.createObjectURL(file);
            const image = new Image();

            image.onload = () => {
                try {
                    const factor = Math.min(
                        1,
                        720 / image.naturalWidth,
                        540 / image.naturalHeight
                    );

                    if (
                        !Number.isFinite(factor) ||
                        factor <= 0
                    ) {
                        throw new Error(
                            "Geçersiz görüntü boyutu."
                        );
                    }

                    const canvas =
                        document.createElement("canvas");

                    canvas.width = Math.max(
                        1,
                        Math.round(image.naturalWidth * factor)
                    );

                    canvas.height = Math.max(
                        1,
                        Math.round(image.naturalHeight * factor)
                    );

                    const context = canvas.getContext("2d");

                    if (!context) {
                        throw new Error(
                            "Fotoğraf işlenemedi."
                        );
                    }

                    context.fillStyle = "#ffffff";

                    context.fillRect(
                        0,
                        0,
                        canvas.width,
                        canvas.height
                    );

                    context.drawImage(
                        image,
                        0,
                        0,
                        canvas.width,
                        canvas.height
                    );

                    const result = canvas.toDataURL(
                        "image/jpeg",
                        0.75
                    );

                    URL.revokeObjectURL(url);

                    if (result.length > 650000) {
                        reject(
                            new Error(
                                "Fotoğraf demo depolaması " +
                                "için fazla büyük."
                            )
                        );
                    } else {
                        resolve(result);
                    }

                } catch (error) {
                    URL.revokeObjectURL(url);

                    reject(
                        new Error(
                            "Fotoğraf işlenemedi."
                        )
                    );
                }
            };

            image.onerror = () => {
                URL.revokeObjectURL(url);

                reject(
                    new Error(
                        "Fotoğraf açılamadı."
                    )
                );
            };

            image.src = url;
        });
    }

    // ADD EQUIPMENT
    form.addEventListener("submit", async event => {
        event.preventDefault();

        if (saving) {
            return;
        }

        const selection = currentContext();

        if (!selection) {
            setMessage(
                "Önce üniversite ve bölüm seçin.",
                true
            );
            return;
        }

        if (!form.reportValidity()) {
            return;
        }

        const name = clean(
            document.getElementById(
                "admEquipmentName"
            ).value
        );

        const model = clean(
            document.getElementById(
                "admModel"
            ).value
        );

        const quantity = Number(
            document.getElementById(
                "admQuantity"
            ).value
        );

        if (
            !name ||
            !model ||
            !Number.isInteger(quantity) ||
            quantity < 1 ||
            quantity > 100
        ) {
            setMessage(
                "Ekipman bilgilerini ve geçerli adedi girin.",
                true
            );
            return;
        }

        if (!selectedPhoto) {
            setMessage(
                "Lütfen ekipman fotoğrafı seçin.",
                true
            );

            dropzone.focus();
            return;
        }

        const duplicate = items.some(item =>
            item.university === selection.university &&
            item.department === selection.department &&
            normalize(item.name) === normalize(name) &&
            normalize(item.model) === normalize(model)
        );

        if (duplicate) {
            setMessage(
                "Bu ekipman modeli zaten kayıtlı. " +
                "Stok Artır düğmesini kullanın.",
                true
            );
            return;
        }

        saving = true;
        submitButton.disabled = true;

        try {
            const photo = await compressPhoto(
                selectedPhoto
            );

            const latestContext = currentContext();

            if (
                !latestContext ||
                latestContext.university !==
                    selection.university ||
                latestContext.department !==
                    selection.department
            ) {
                setMessage(
                    "Çalışma alanı değişti. " +
                    "Lütfen formu yeniden doldurun.",
                    true
                );
                return;
            }

            const entry = {
                id:
                    `added-${Date.now()}-` +
                    Math.random().toString(36).slice(2, 8),

                university: selection.university,
                department: selection.department,
                name,
                model,
                stock: quantity,
                image: photo
            };

            if (saveItems([...items, entry])) {
                form.reset();
                clearPhoto();
                renderInventory();

                setMessage(
                    `${name} eklendi (demo).`
                );
            }

        } catch (error) {
            setMessage(
                error.message || "Fotoğraf eklenemedi.",
                true
            );

        } finally {
            saving = false;
            submitButton.disabled = false;
        }
    });

    // INITIAL DISPLAY
    updateDepartmentOptions();

});
