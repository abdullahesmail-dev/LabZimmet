
"use strict";

// LabZimmet — Admin inventory, images and inline editing.
// Existing API endpoints and H2 records are not changed.

document.addEventListener("DOMContentLoaded", () => {

    const API = "/yonetim/api";
    const MAX_PHOTO_BYTES = 5 * 1024 * 1024;
    const WORKSPACE_KEY = "labzimmet.admin.workspace.v1";

    const byId = id => document.getElementById(id);

    // =====================================
    // ELEMENTS
    // =====================================

    const universityInput = byId("admUniversity");
    const universityList = byId("admUniversities");
    const departmentSelect = byId("admDepartment");

    const equipmentList = byId("admEquipmentList");
    const equipmentCount = byId("admEquipmentCount");

    const equipmentForm = byId("admEquipmentForm");
    const equipmentFields = byId("admEquipmentFields");
    const formLockHint = byId("admFormLockHint");

    const nameInput = byId("admEquipmentName");
    const modelInput = byId("admModel");
    const quantityInput = byId("admQuantity");

    const submitButton = byId("admSubmitButton");
    const feedback = byId("admFeedback");

    const photoInput = byId("admPhoto");
    const dropzone = byId("admDropzone");
    const dropTitle = byId("admDropTitle");
    const dropHelp = byId("admDropHelp");
    const imagePreview = byId("admImagePreview");

    // Do not initialize on a page without inventory elements.

    if (
        !universityInput ||
        !universityList ||
        !departmentSelect ||
        !equipmentList ||
        !equipmentCount ||
        !equipmentForm ||
        !equipmentFields ||
        !formLockHint ||
        !nameInput ||
        !modelInput ||
        !quantityInput ||
        !submitButton ||
        !feedback
    ) {
        return;
    }

    const csrfToken = document.querySelector(
        'meta[name="_csrf"]'
    )?.content;

    const csrfHeader = document.querySelector(
        'meta[name="_csrf_header"]'
    )?.content;

    // =====================================
    // STATE
    // =====================================

    let universities = [];
    let departments = [];

    let saving = false;

    let createPhoto = null;
    let createPreviewUrl = null;

    let departmentRequestId = 0;
    let equipmentRequestId = 0;

    // Show status messages on inventory pages too.

    const listFeedback = document.createElement("p");

    listFeedback.className = "adm-feedback";

    listFeedback.setAttribute("role", "status");
    listFeedback.setAttribute("aria-live", "polite");

    equipmentList.before(listFeedback);

    // =====================================
    // UTILITIES
    // =====================================

    const clean = value =>
        String(value ?? "")
            .trim()
            .replace(/\s+/g, " ");

    const normalize = value =>
        clean(value).toLocaleLowerCase("tr-TR");

    function make(
        tag,
        className = "",
        text = ""
    ) {

        const element = document.createElement(tag);

        if (className) {
            element.className = className;
        }

        element.textContent = text;

        return element;
    }

    function setFeedback(
        message,
        isError = false
    ) {

        for (const element of [
            feedback,
            listFeedback
        ]) {

            element.textContent = message;

            element.classList.toggle(
                "is-error",
                isError
            );
        }
    }

    function csrfHeaders() {

        if (!csrfToken || !csrfHeader) {

            throw new Error(
                "Güvenlik bilgisi bulunamadı. " +
                "Sayfayı yenileyin."
            );
        }

        return {
            [csrfHeader]: csrfToken
        };
    }

    async function fetchJSON(
        url,
        options = {}
    ) {

        const response = await fetch(url, {

            credentials: "same-origin",

            ...options,

            headers: {
                Accept: "application/json",
                ...(options.headers || {})
            }
        });

        const type =
            response.headers.get("content-type") || "";

        let body = null;

        if (type.includes("application/json")) {

            try {

                body = await response.json();

            } catch (_) {

                // Invalid JSON response.
            }
        }

        if (!response.ok) {

            if (response.status === 413) {

                throw new Error(
                    body?.message ||
                    "Dosya boyutu en fazla 5 MB olabilir."
                );
            }

            if (response.status === 403) {

                throw new Error(
                    "Yetki veya oturum hatası. " +
                    "Sayfayı yenileyin."
                );
            }

            throw new Error(
                body?.message ||
                `İşlem başarısız (HTTP ${response.status}).`
            );
        }

        if (body === null) {

            throw new Error(
                "Sunucu JSON yanıtı vermedi. " +
                "Oturumu kontrol edin."
            );
        }

        return body;
    }

    // =====================================
    // UNIVERSITY AND DEPARTMENT
    // =====================================

    function selectedUniversity() {

        return universities.find(
            university =>
                normalize(university.name) ===
                normalize(universityInput.value)
        ) || null;
    }

    function selectedDepartment() {

        const id = Number(
            departmentSelect.value
        );

        return departments.find(
            department =>
                department.id === id &&
                id > 0
        ) || null;
    }

    function currentContext() {

        const university = selectedUniversity();
        const department = selectedDepartment();

        if (!university || !department) {
            return null;
        }

        return {
            universityId: university.id,
            departmentId: department.id
        };
    }

    // =====================================
    // REMEMBER WORKSPACE
    // =====================================

    function readWorkspace() {

        try {

            const saved = JSON.parse(
                sessionStorage.getItem(
                    WORKSPACE_KEY
                )
            );

            if (
                !saved ||
                !Number.isSafeInteger(
                    saved.universityId
                ) ||
                !Number.isSafeInteger(
                    saved.departmentId
                )
            ) {
                return null;
            }

            return saved;

        } catch (_) {

            return null;
        }
    }

    function rememberWorkspace() {

        const context = currentContext();

        if (!context) {
            return;
        }

        try {

            sessionStorage.setItem(
                WORKSPACE_KEY,
                JSON.stringify(context)
            );

        } catch (_) {

            // Browser storage is optional.
        }
    }

    // =====================================
    // FORM STATE
    // =====================================

    function updateFormState() {

        const enabled =
            Boolean(currentContext()) && !saving;

        equipmentFields.disabled = !enabled;

        universityInput.disabled =
            saving || universities.length === 0;

        departmentSelect.disabled =
            saving || !selectedUniversity();

        formLockHint.hidden =
            Boolean(currentContext());

        const hint = formLockHint.querySelector("p");

        if (hint && !currentContext()) {

            hint.textContent =
                "Ekipman eklemek için kayıtlı bir " +
                "üniversite ve bölüm seçin.";
        }

        if (dropzone) {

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

        equipmentList.querySelectorAll(
            ".adm-stock-action button, " +
            ".adm-stock-action input, " +
            ".adm-inline-editor button, " +
            ".adm-inline-editor input"
        ).forEach(element => {

            element.disabled = saving;
        });
    }

    // =====================================
    // IMAGE VALIDATION
    // =====================================

    function validatePhoto(file) {

        if (!file) {
            return "Fotoğraf seçilmedi.";
        }

        if (file.size > MAX_PHOTO_BYTES) {
            return "Dosya boyutu en fazla 5 MB olabilir.";
        }

        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp"
        ];

        if (!allowedTypes.includes(file.type)) {

            return (
                "Yalnızca JPG, PNG veya WebP " +
                "yükleyebilirsiniz."
            );
        }

        if (file.size < 1) {

            return "Fotoğraf en fazla 5 MB olmalıdır.";
        }

        return null;
    }

    // =====================================
    // CREATE FORM PHOTO
    // =====================================

    function resetCreatePhoto() {

        createPhoto = null;

        if (photoInput) {
            photoInput.value = "";
        }

        if (createPreviewUrl) {

            URL.revokeObjectURL(
                createPreviewUrl
            );
        }

        createPreviewUrl = null;

        if (imagePreview) {

            imagePreview.hidden = true;
            imagePreview.removeAttribute("src");
        }

        if (dropTitle) {

            dropTitle.textContent =
                "Fotoğraf seçin veya buraya sürükleyin";
        }

        if (dropHelp) {

            dropHelp.textContent =
                "JPG, PNG veya WebP · En fazla 5 MB";
        }
    }

    function selectCreatePhoto(file) {

        const error = validatePhoto(file);

        if (error) {

            resetCreatePhoto();
            setFeedback(error, true);

            return;
        }

        resetCreatePhoto();

        createPhoto = file;

        createPreviewUrl =
            URL.createObjectURL(file);

        if (imagePreview) {

            imagePreview.src = createPreviewUrl;
            imagePreview.hidden = false;
        }

        if (dropTitle) {
            dropTitle.textContent = file.name;
        }

        if (dropHelp) {

            dropHelp.textContent =
                "Fotoğraf hazır. " +
                "Ekipman Ekle ile kaydedin.";
        }

        setFeedback("");
    }

    if (photoInput) {

        photoInput.addEventListener(
            "change",
            () => {

                const file =
                    photoInput.files?.[0];

                if (file) {
                    selectCreatePhoto(file);
                }
            }
        );
    }

    if (dropzone && photoInput) {

        const enabled = () =>
            Boolean(currentContext()) && !saving;

        dropzone.addEventListener(
            "click",
            () => {

                if (enabled()) {
                    photoInput.click();
                }
            }
        );

        dropzone.addEventListener(
            "keydown",
            event => {

                if (
                    enabled() &&
                    ["Enter", " "].includes(event.key)
                ) {

                    event.preventDefault();
                    photoInput.click();
                }
            }
        );

        dropzone.addEventListener(
            "dragover",
            event => {

                if (!enabled()) {
                    return;
                }

                event.preventDefault();

                dropzone.classList.add(
                    "is-dragover"
                );
            }
        );

        dropzone.addEventListener(
            "dragleave",
            () => {

                dropzone.classList.remove(
                    "is-dragover"
                );
            }
        );

        dropzone.addEventListener(
            "drop",
            event => {

                event.preventDefault();

                dropzone.classList.remove(
                    "is-dragover"
                );

                if (!enabled()) {
                    return;
                }

                const file =
                    event.dataTransfer?.files?.[0];

                if (file) {
                    selectCreatePhoto(file);
                }
            }
        );
    }

    // =====================================
    // INVENTORY DISPLAY
    // =====================================

    function showEmpty(
        title,
        description
    ) {

        equipmentList.replaceChildren();

        const wrapper = make(
            "div",
            "adm-empty"
        );

        wrapper.append(
            make("h3", "", title),
            make("p", "", description)
        );

        equipmentList.append(wrapper);
    }

    function setCount(count) {

        equipmentCount.textContent =
            `${count} ekipman türü`;
    }

    // =====================================
    // DEFAULT EQUIPMENT IMAGES
    // =====================================

    function defaultImage(name) {

        const value = normalize(name);

        if (value.includes("raspberry")) {

            return "/images/Raspberry_Pi_5.jpeg";
        }

        if (value.includes("arduino")) {

            return "/images/Arduino_Uno.jpeg";
        }

        if (value.includes("osiloskop")) {

            return "/images/Osiloskop.jpeg";
        }

        if (value.includes("3d")) {

            return "/images/3D_Yazıcı.jpeg";
        }

        return null;
    }

    function createImage(
        name,
        imageUrl
    ) {

        const source =
            imageUrl || defaultImage(name);

        const placeholder = () => {

            const box = make(
                "div",
                "adm-item-image",
                "—"
            );

            box.style.display = "grid";
            box.style.placeItems = "center";
            box.style.background = "#edf5f2";

            return box;
        };

        if (!source) {
            return placeholder();
        }

        const image = make(
            "img",
            "adm-item-image"
        );

        image.src = source;
        image.alt = name;
        image.loading = "lazy";

        image.addEventListener(
            "error",
            () => {

                image.replaceWith(
                    placeholder()
                );

            },
            { once: true }
        );

        return image;
    }

    // =====================================
    // UPLOAD PHOTO TO H2 EQUIPMENT
    // =====================================

    async function uploadPhoto(
        id,
        file
    ) {

        const error = validatePhoto(file);

        if (error) {
            throw new Error(error);
        }

        const data = new FormData();

        data.append("file", file);

        return fetchJSON(
            `${API}/ekipmanlar/${id}/foto`,
            {
                method: "POST",

                headers: csrfHeaders(),

                body: data
            }
        );
    }

    // =====================================
    // RENDER EQUIPMENT
    // =====================================

    function renderEquipment(items) {

        equipmentList.replaceChildren();

        setCount(items.length);

        if (items.length === 0) {

            showEmpty(
                "Henüz ekipman bulunmuyor",
                "Bu bölümde kayıtlı ekipman yok."
            );

            return;
        }

        for (const item of items) {

            // =====================================
            // EQUIPMENT ROW
            // =====================================

            const row = make(
                "article",
                "adm-equipment-row"
            );

            const image = createImage(
                item.name,
                item.imageUrl
            );

            const info = make(
                "div",
                "adm-item-info"
            );

            const nameText = make(
                "h3",
                "adm-item-name",
                item.name
            );

            const metaText = make(
                "p",
                "adm-item-meta",
                `${item.model} · Toplam stok: ${item.stock}`
            );

            info.append(
                nameText,
                metaText
            );

            // =====================================
            // RIGHT SIDE ACTIONS
            // =====================================

            const action = make(
                "div",
                "adm-stock-action"
            );

            const stockInput = make("input");

            stockInput.type = "number";
            stockInput.value = "1";
            stockInput.min = "1";
            stockInput.max = "100";
            stockInput.step = "1";

            stockInput.setAttribute(
                "aria-label",
                `${item.name} için eklenecek adet`
            );

            const stockButton = make(
                "button",
                "",
                "Stok Artır"
            );

            stockButton.type = "button";

            stockButton.dataset.equipmentId =
                String(item.id);

            const editButton = make(
                "button",
                "adm-edit-button",
                "Düzenle"
            );

            editButton.type = "button";

            editButton.setAttribute(
                "aria-expanded",
                "false"
            );

            action.append(
                stockInput,
                stockButton,
                editButton
            );

            // =====================================
            // INLINE EDIT FORM
            // =====================================

            const editForm = make(
                "form",
                "adm-inline-editor"
            );

            editForm.hidden = true;

            const title = make(
                "div",
                "adm-editor-heading",
                "Ekipman bilgilerini düzenle"
            );

            // Name

            const nameLabel = make(
                "label",
                "",
                "Ekipman adı"
            );

            const editName = make("input");

            editName.type = "text";
            editName.value = item.name;
            editName.maxLength = 160;
            editName.required = true;

            nameLabel.append(editName);

            // Model

            const modelLabel = make(
                "label",
                "",
                "Model"
            );

            const editModel = make("input");

            editModel.type = "text";
            editModel.value = item.model;
            editModel.maxLength = 120;
            editModel.required = true;

            modelLabel.append(editModel);

            // =====================================
            // CURRENT IMAGE + REPLACEMENT
            // =====================================

            const photoPanel = make(
                "div",
                "adm-editor-photo"
            );

            const photoHeading = make(
                "div",
                "adm-editor-photo-heading",
                "Ekipman fotoğrafı"
            );

            const photoContent = make(
                "div",
                "adm-editor-photo-content"
            );

            const photoPreview = make(
                "div",
                "adm-editor-photo-preview"
            );

            const photoStatus = make(
                "p",
                "adm-editor-photo-status"
            );

            const photoControls = make(
                "div",
                "adm-editor-photo-controls"
            );

            const changePhotoButton = make(
                "button",
                "adm-editor-photo-select",
                "Fotoğrafı Değiştir"
            );

            changePhotoButton.type = "button";

            const editPhotoInput = make("input");

            editPhotoInput.type = "file";

            editPhotoInput.accept =
                "image/jpeg,image/png,image/webp";

            editPhotoInput.hidden = true;
            editPhotoInput.style.display = "none";

            const photoHelp = make(
                "small",
                "adm-editor-photo-help",
                "JPG, PNG veya WebP · En fazla 5 MB"
            );

            photoControls.append(
                photoStatus,
                changePhotoButton,
                editPhotoInput,
                photoHelp
            );

            photoContent.append(
                photoPreview,
                photoControls
            );

            photoPanel.append(
                photoHeading,
                photoContent
            );

            // =====================================
            // EDIT ACTION BUTTONS
            // =====================================

            const editActions = make(
                "div",
                "adm-inline-editor-actions"
            );

            const cancelButton = make(
                "button",
                "adm-edit-cancel",
                "Vazgeç"
            );

            cancelButton.type = "button";

            const saveButton = make(
                "button",
                "adm-edit-save",
                "Kaydet"
            );

            saveButton.type = "submit";

            editActions.append(
                cancelButton,
                saveButton
            );

            editForm.append(
                title,
                nameLabel,
                modelLabel,
                photoPanel,
                editActions
            );

            row.append(
                image,
                info,
                action,
                editForm
            );

            equipmentList.append(row);

            // =====================================
            // EDITOR IMAGE STATE
            // =====================================

            let pendingPhoto = null;
            let editorPreviewUrl = null;

            function showEditorPhotoError(
                message,
                status = "Fotoğraf yüklenemedi"
            ) {

                photoStatus.textContent =
                    status;

                photoHelp.textContent = message;

                photoHelp.classList.add(
                    "adm-feedback",
                    "is-error"
                );
            }

            function resetEditorPhoto() {

                if (editorPreviewUrl) {

                    URL.revokeObjectURL(
                        editorPreviewUrl
                    );
                }

                editorPreviewUrl = null;
                pendingPhoto = null;

                editPhotoInput.value = "";

                photoPreview.replaceChildren(
                    createImage(
                        item.name,
                        item.imageUrl
                    )
                );

                photoStatus.textContent =
                    item.imageUrl
                        ? "Mevcut fotoğraf"
                        : "Varsayılan ekipman görseli";

                photoHelp.textContent =
                    "JPG, PNG veya WebP · En fazla 5 MB";

                photoHelp.classList.remove(
                    "adm-feedback",
                    "is-error"
                );
            }

            function closeEditor() {

                if (saving) {
                    return;
                }

                resetEditorPhoto();

                editName.value = item.name;
                editModel.value = item.model;

                editForm.hidden = true;

                editButton.setAttribute(
                    "aria-expanded",
                    "false"
                );
            }

            editForm.addEventListener(
                "labzimmet:close-editor",
                closeEditor
            );

            // =====================================
            // OPEN EDITOR
            // =====================================

            editButton.addEventListener(
                "click",
                () => {

                    if (saving) {
                        return;
                    }

                    const wasOpen =
                        !editForm.hidden;

                    equipmentList.querySelectorAll(
                        ".adm-inline-editor"
                    ).forEach(form => {

                        form.dispatchEvent(
                            new Event(
                                "labzimmet:close-editor"
                            )
                        );
                    });

                    if (wasOpen) {
                        return;
                    }

                    resetEditorPhoto();

                    editForm.hidden = false;

                    editButton.setAttribute(
                        "aria-expanded",
                        "true"
                    );

                    editName.focus();
                }
            );

            cancelButton.addEventListener(
                "click",
                closeEditor
            );

            // =====================================
            // CHOOSE NEW IMAGE
            // =====================================

            changePhotoButton.addEventListener(
                "click",
                () => {

                    if (!saving) {
                        editPhotoInput.click();
                    }
                }
            );

            editPhotoInput.addEventListener(
                "change",
                () => {

                    const file =
                        editPhotoInput.files?.[0];

                    if (!file || saving) {
                        return;
                    }

                    const error =
                        validatePhoto(file);

                    if (error) {

                        resetEditorPhoto();

                        showEditorPhotoError(
                            error,
                            "Fotoğraf kabul edilmedi"
                        );

                        return;
                    }

                    if (editorPreviewUrl) {

                        URL.revokeObjectURL(
                            editorPreviewUrl
                        );
                    }

                    pendingPhoto = file;

                    editorPreviewUrl =
                        URL.createObjectURL(file);

                    const preview = make("img");

                    preview.src = editorPreviewUrl;

                    preview.alt =
                        "Seçilen yeni ekipman fotoğrafı";

                    photoPreview.replaceChildren(
                        preview
                    );

                    photoStatus.textContent =
                        "Yeni fotoğraf seçildi";

                    photoHelp.textContent =
                        file.name;

                    photoHelp.classList.remove(
                        "adm-feedback",
                        "is-error"
                    );

                    setFeedback("");
                }
            );

            // =====================================
            // SAVE NAME / MODEL / IMAGE
            // =====================================

            editForm.addEventListener(
                "submit",
                async event => {

                    event.preventDefault();

                    if (saving) {
                        return;
                    }

                    const name = clean(
                        editName.value
                    );

                    const model = clean(
                        editModel.value
                    );

                    if (!name || !model) {

                        setFeedback(
                            "Ekipman adı ve model zorunludur.",
                            true
                        );

                        return;
                    }

                    let headers;

                    try {

                        headers = csrfHeaders();

                    } catch (error) {

                        setFeedback(
                            error.message,
                            true
                        );

                        return;
                    }

                    saving = true;

                    updateFormState();

                    saveButton.textContent =
                        "Kaydediliyor...";

                    setFeedback(
                        "Ekipman güncelleniyor..."
                    );

                    try {

                        // 1. Update name and model

                        const updated = await fetchJSON(
                            `${API}/ekipmanlar/${item.id}`,
                            {
                                method: "PUT",

                                headers: {
                                    "Content-Type":
                                        "application/json",

                                    ...headers
                                },

                                body: JSON.stringify({
                                    name,
                                    model
                                })
                            }
                        );

                        item.name = updated.name;
                        item.model = updated.model;

                        nameText.textContent =
                            updated.name;

                        metaText.textContent =
                            `${updated.model} · Toplam stok: ${item.stock}`;

                        // 2. Upload image if changed

                        if (pendingPhoto) {

                            try {

                                await uploadPhoto(
                                    item.id,
                                    pendingPhoto
                                );

                            } catch (error) {

                                showEditorPhotoError(
                                    error.message
                                );

                                setFeedback(
                                    "Ad ve model kaydedildi; " +
                                    "fotoğraf yüklenemedi: " +
                                    error.message +
                                    ". Aynı düzenleme ekranından " +
                                    "tekrar deneyin.",
                                    true
                                );

                                // Keep image selected for retry.
                                return;
                            }
                        }

                        resetEditorPhoto();

                        // 3. Refresh equipment

                        const refreshed =
                            await refreshEquipment();

                        setFeedback(
                            refreshed
                                ? "Ekipman başarıyla güncellendi."
                                : "Değişiklik kaydedildi, " +
                                  "ancak liste yenilenemedi.",
                            !refreshed
                        );

                    } catch (error) {

                        setFeedback(
                            error.message,
                            true
                        );

                    } finally {

                        saving = false;

                        if (saveButton.isConnected) {

                            saveButton.textContent =
                                "Kaydet";
                        }

                        updateFormState();
                    }
                }
            );
        }

        updateFormState();
    }

    // =====================================
    // INCREASE STOCK
    // =====================================

    equipmentList.addEventListener(
        "click",
        async event => {

            const button =
                event.target instanceof Element
                    ? event.target.closest(
                        "button[data-equipment-id]"
                    )
                    : null;

            if (!button || saving) {
                return;
            }

            const row = button.closest(
                ".adm-equipment-row"
            );

            const input = row?.querySelector(
                '.adm-stock-action input[type="number"]'
            );

            const id = Number(
                button.dataset.equipmentId
            );

            const quantity = Number(
                input?.value
            );

            if (
                !Number.isSafeInteger(id) ||
                id <= 0 ||
                !Number.isInteger(quantity) ||
                quantity < 1 ||
                quantity > 100
            ) {

                setFeedback(
                    "1 ile 100 arasında geçerli adet girin.",
                    true
                );

                return;
            }

            let headers;

            try {

                headers = csrfHeaders();

            } catch (error) {

                setFeedback(
                    error.message,
                    true
                );

                return;
            }

            saving = true;

            updateFormState();

            button.textContent =
                "Kaydediliyor...";

            setFeedback(
                "Stok güncelleniyor..."
            );

            try {

                const result = await fetchJSON(
                    `${API}/ekipmanlar/${id}/stok`,
                    {
                        method: "POST",

                        headers: {
                            "Content-Type":
                                "application/json",

                            ...headers
                        },

                        body: JSON.stringify({
                            quantity
                        })
                    }
                );

                const refreshed =
                    await refreshEquipment();

                setFeedback(
                    refreshed
                        ? `${result.name}: ` +
                          `${result.addedQuantity} adet eklendi. ` +
                          `Toplam stok: ${result.totalStock}.`
                        : "Stok kaydedildi, " +
                          "ancak liste yenilenemedi.",
                    !refreshed
                );

            } catch (error) {

                setFeedback(
                    error.message,
                    true
                );

            } finally {

                saving = false;

                if (button.isConnected) {

                    button.textContent =
                        "Stok Artır";
                }

                updateFormState();
            }
        }
    );

    // =====================================
    // LOAD UNIVERSITIES
    // =====================================

    async function loadUniversities() {

        universityInput.disabled = true;

        setCount(0);

        showEmpty(
            "Üniversiteler yükleniyor",
            "H2 veritabanından bilgiler alınıyor."
        );

        try {

            universities = await fetchJSON(
                `${API}/universiteler`
            );

            universityList.replaceChildren();

            for (const university of universities) {

                universityList.append(
                    new Option(
                        university.name,
                        university.name
                    )
                );
            }

            showEmpty(
                "Çalışma alanı seçilmedi",
                "Üniversite ve bölüm seçin."
            );

            updateFormState();

            const saved = readWorkspace();

            const university =
                universities.find(
                    item =>
                        item.id ===
                        saved?.universityId
                );

            if (university) {

                universityInput.value =
                    university.name;

                await universityChanged(
                    saved.departmentId
                );
            }

        } catch (error) {

            showEmpty(
                "Üniversiteler yüklenemedi",
                error.message
            );

            setFeedback(
                error.message,
                true
            );

        } finally {

            updateFormState();
        }
    }

    // =====================================
    // LOAD DEPARTMENTS
    // =====================================

    async function universityChanged(
        restoreDepartmentId = null
    ) {

        if (saving) {
            return;
        }

        const requestId =
            ++departmentRequestId;

        ++equipmentRequestId;

        departments = [];

        departmentSelect.replaceChildren(
            new Option(
                "Önce üniversite seçin",
                ""
            )
        );

        equipmentForm.reset();
        resetCreatePhoto();

        setCount(0);

        const university =
            selectedUniversity();

        updateFormState();

        if (!university) {

            showEmpty(
                "Üniversite seçin",
                "Kayıtlı bir üniversite seçin."
            );

            return;
        }

        showEmpty(
            "Bölümler yükleniyor",
            "Üniversite bölümleri alınıyor."
        );

        try {

            const result = await fetchJSON(
                `${API}/universiteler/${university.id}/bolumler`
            );

            if (
                requestId !== departmentRequestId
            ) {
                return;
            }

            departments = result;

            departmentSelect.replaceChildren(
                new Option(
                    "Bölüm seçin",
                    ""
                )
            );

            for (const department of departments) {

                departmentSelect.add(
                    new Option(
                        department.name,
                        String(department.id)
                    )
                );
            }

            departmentSelect.add(
                new Option(
                    "Diğer",
                    "other"
                )
            );

            const previousDepartmentExists =
                restoreDepartmentId &&
                departments.some(
                    department =>
                        department.id ===
                        restoreDepartmentId
                );

            if (previousDepartmentExists) {

                departmentSelect.value =
                    String(restoreDepartmentId);

                await departmentChanged();

            } else {

                showEmpty(
                    "Bölüm seçilmedi",
                    "Ekipmanları görmek için bölüm seçin."
                );
            }

        } catch (error) {

            if (
                requestId === departmentRequestId
            ) {

                showEmpty(
                    "Bölümler yüklenemedi",
                    error.message
                );

                setFeedback(
                    error.message,
                    true
                );
            }

        } finally {

            updateFormState();
        }
    }

    // =====================================
    // DEPARTMENT CHANGED
    // =====================================

    async function departmentChanged() {

        if (saving) {
            return;
        }

        const requestId =
            ++equipmentRequestId;

        equipmentForm.reset();
        resetCreatePhoto();

        setCount(0);

        updateFormState();

        const context = currentContext();

        if (!context) {

            showEmpty(
                "Bölüm seçilmedi",
                departmentSelect.value === "other"
                    ? "Diğer seçeneğiyle ekipman eklenemez."
                    : "Önce kayıtlı bir bölüm seçin."
            );

            return;
        }

        rememberWorkspace();

        await refreshEquipment(
            requestId
        );
    }

    // =====================================
    // REFRESH EQUIPMENT
    // =====================================

    async function refreshEquipment(
        requestId = ++equipmentRequestId
    ) {

        const context = currentContext();

        if (!context) {
            return false;
        }

        showEmpty(
            "Ekipmanlar yükleniyor",
            "Gerçek stok bilgileri alınıyor."
        );

        try {

            const items = await fetchJSON(
                `${API}/bolumler/${context.departmentId}/ekipmanlar`
            );

            if (
                requestId !== equipmentRequestId
            ) {
                return false;
            }

            renderEquipment(items);

            return true;

        } catch (error) {

            if (
                requestId === equipmentRequestId
            ) {

                showEmpty(
                    "Ekipmanlar yüklenemedi",
                    error.message
                );

                setFeedback(
                    error.message,
                    true
                );
            }

            return false;
        }
    }

    // =====================================
    // CREATE NEW EQUIPMENT
    // =====================================

    equipmentForm.addEventListener(
        "submit",
        async event => {

            event.preventDefault();

            if (saving) {
                return;
            }

            const context = currentContext();

            if (!context) {

                setFeedback(
                    "Önce üniversite ve bölüm seçin.",
                    true
                );

                return;
            }

            if (!equipmentForm.reportValidity()) {
                return;
            }

            const name = clean(
                nameInput.value
            );

            const model = clean(
                modelInput.value
            );

            const quantity = Number(
                quantityInput.value
            );

            if (
                !name ||
                !model ||
                !Number.isInteger(quantity) ||
                quantity < 1 ||
                quantity > 100
            ) {

                setFeedback(
                    "Ekipman bilgilerini ve adedi kontrol edin.",
                    true
                );

                return;
            }

            let headers;

            try {

                headers = csrfHeaders();

            } catch (error) {

                setFeedback(
                    error.message,
                    true
                );

                return;
            }

            const photoToUpload =
                createPhoto;

            saving = true;

            updateFormState();

            submitButton.textContent =
                "Kaydediliyor...";

            setFeedback(
                "Ekipman kaydediliyor..."
            );

            try {

                const created = await fetchJSON(
                    `${API}/ekipmanlar`,
                    {
                        method: "POST",

                        headers: {
                            "Content-Type":
                                "application/json",

                            ...headers
                        },

                        body: JSON.stringify({

                            universityId:
                                context.universityId,

                            departmentId:
                                context.departmentId,

                            name,
                            model,
                            quantity
                        })
                    }
                );

                let photoError = null;

                if (photoToUpload) {

                    try {

                        await uploadPhoto(
                            created.id,
                            photoToUpload
                        );

                    } catch (error) {

                        photoError =
                            error.message;
                    }
                }

                equipmentForm.reset();
                resetCreatePhoto();

                const refreshed =
                    await refreshEquipment();

                if (photoError) {

                    setFeedback(
                        `${created.name} kaydedildi ` +
                        "ancak fotoğraf yüklenemedi: " +
                        `${photoError}. ` +
                        "Kayıtlı Ekipmanlar sayfasından " +
                        "Düzenle ile tekrar yükleyin.",
                        true
                    );

                } else {

                    setFeedback(
                        refreshed
                            ? `${created.name} başarıyla kaydedildi. ` +
                              `${created.stock} fiziksel cihaz eklendi.`
                            : "Ekipman kaydedildi, " +
                              "ancak liste yenilenemedi.",
                        !refreshed
                    );
                }

            } catch (error) {

                setFeedback(
                    error.message,
                    true
                );

            } finally {

                saving = false;

                submitButton.textContent =
                    "Ekipman Ekle";

                updateFormState();
            }
        }
    );

    // =====================================
    // LIVE ACADEMIC CATALOG UPDATES
    // =====================================

    window.addEventListener(
        "labzimmet:academic-created",
        event => {

            const detail = event.detail;

            if (!detail?.record) {
                return;
            }

            const record = detail.record;

            // New university

            if (
                detail.kind === "university" &&
                !universities.some(
                    university =>
                        university.id === record.id
                )
            ) {

                universities.push(record);

                universityList.append(
                    new Option(
                        record.name,
                        record.name
                    )
                );

                updateFormState();
            }

            // New department

            if (
                detail.kind === "department" &&
                selectedUniversity()?.id ===
                    detail.universityId &&
                !departments.some(
                    department =>
                        department.id === record.id
                )
            ) {

                departments.push(record);

                const other = Array.from(
                    departmentSelect.options
                ).find(
                    option =>
                        option.value === "other"
                );

                departmentSelect.add(
                    new Option(
                        record.name,
                        String(record.id)
                    ),
                    other || null
                );

                updateFormState();
            }
        }
    );

    // =====================================
    // EVENTS
    // =====================================

    universityInput.addEventListener(
        "input",
        () => universityChanged()
    );

    universityInput.addEventListener(
        "change",
        () => universityChanged()
    );

    departmentSelect.addEventListener(
        "change",
        departmentChanged
    );

    window.addEventListener(
        "beforeunload",
        () => {

            if (createPreviewUrl) {

                URL.revokeObjectURL(
                    createPreviewUrl
                );
            }
        }
    );

    // =====================================
    // INITIALIZATION
    // =====================================

    equipmentFields.disabled = true;

    resetCreatePhoto();

    loadUniversities();

});
