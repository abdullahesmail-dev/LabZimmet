
"use strict";

/*
 * LabZimmet — Academic Catalog Management
 * Step 74.5
 *
 * University and department records in H2.
 * No localStorage.
 */

document.addEventListener("DOMContentLoaded", () => {

    const API = "/yonetim/api";

    const dialog =
        document.getElementById("academicDialog");

    const openButton =
        document.getElementById("academicManageButton");

    const closeButton =
        document.getElementById("academicCloseButton");

    const universityList =
        document.getElementById("academicUniversityList");

    const departmentList =
        document.getElementById("academicDepartmentList");

    const selectedUniversityLabel =
        document.getElementById("academicSelectedUniversity");

    const addUniversityButton =
        document.getElementById(
            "academicAddUniversityButton"
        );

    const addDepartmentButton =
        document.getElementById(
            "academicAddDepartmentButton"
        );

    const universityForm =
        document.getElementById("academicUniversityForm");

    const departmentForm =
        document.getElementById("academicDepartmentForm");

    const universityNameInput =
        document.getElementById("academicUniversityName");

    const departmentNameInput =
        document.getElementById("academicDepartmentName");

    const cancelUniversityButton =
        document.getElementById(
            "academicCancelUniversity"
        );

    const cancelDepartmentButton =
        document.getElementById(
            "academicCancelDepartment"
        );

    const feedback =
        document.getElementById("academicFeedback");

    if (!dialog || !openButton) {
        return;
    }

    const csrfToken =
        document.querySelector('meta[name="_csrf"]')
            ?.content;

    const csrfHeader =
        document.querySelector(
            'meta[name="_csrf_header"]'
        )?.content;

    let universities = [];
    let departments = [];

    let selectedUniversityId = null;
    let departmentRequestId = 0;
    let busy = false;

    function setFeedback(message, isError = false) {
        feedback.textContent = message;
        feedback.classList.toggle("is-error", isError);
    }

    function clean(value) {
        return String(value ?? "")
            .trim()
            .replace(/\s+/g, " ");
    }

    function createElement(
            tag,
            className = "",
            content = "") {

        const element = document.createElement(tag);
        element.className = className;
        element.textContent = content;
        return element;
    }

    async function requestJSON(
            url,
            method = "GET",
            payload = null) {

        const headers = {
            Accept: "application/json"
        };

        if (payload !== null) {
            if (!csrfHeader || !csrfToken) {
                throw new Error(
                    "Güvenlik bilgisi bulunamadı. " +
                    "Sayfayı yenileyin."
                );
            }

            headers["Content-Type"] =
                "application/json";

            headers[csrfHeader] = csrfToken;
        }

        const response = await fetch(url, {
            method,
            credentials: "same-origin",
            headers,
            ...(payload !== null
                ? { body: JSON.stringify(payload) }
                : {})
        });

        const contentType =
            response.headers.get("content-type") || "";

        const data = contentType.includes(
            "application/json"
        ) ? await response.json() : null;

        if (!response.ok) {
            throw new Error(
                data?.message ||
                `İşlem başarısız: HTTP ${response.status}`
            );
        }

        if (data === null) {
            throw new Error(
                "Sunucu geçerli JSON yanıtı vermedi."
            );
        }

        return data;
    }

    function selectedUniversity() {
        return universities.find(
            university =>
                university.id === selectedUniversityId
        ) || null;
    }

    function hideForms() {
        universityForm.hidden = true;
        departmentForm.hidden = true;
        universityForm.reset();
        departmentForm.reset();
    }

    function renderUniversities() {

        universityList.replaceChildren();

        if (universities.length === 0) {
            universityList.append(
                createElement(
                    "p",
                    "academic-empty",
                    "Henüz kayıtlı üniversite yok."
                )
            );
            return;
        }

        universities.forEach(university => {

            const button = createElement(
                "button",
                "academic-item",
                university.name
            );

            button.type = "button";

            button.setAttribute(
                "aria-pressed",
                String(
                    selectedUniversityId === university.id
                )
            );

            button.addEventListener("click", async () => {

                if (busy) {
                    return;
                }

                selectedUniversityId = university.id;

                departmentForm.hidden = true;
                departmentForm.reset();

                renderUniversities();
                await loadDepartments();
            });

            universityList.append(button);
        });
    }

    function renderDepartments() {

        departmentList.replaceChildren();

        if (!selectedUniversityId) {
            departmentList.append(
                createElement(
                    "p",
                    "academic-empty",
                    "Önce bir üniversite seçin."
                )
            );
            return;
        }

        if (departments.length === 0) {
            departmentList.append(
                createElement(
                    "p",
                    "academic-empty",
                    "Bu üniversitede henüz kayıtlı bölüm yok."
                )
            );
            return;
        }

        departments.forEach(department => {
            departmentList.append(
                createElement(
                    "div",
                    "academic-item",
                    department.name
                )
            );
        });
    }

    async function loadDepartments() {

        const requestId = ++departmentRequestId;
        const university = selectedUniversity();

        departments = [];

        selectedUniversityLabel.textContent =
            university
                ? university.name
                : "Üniversite seçin";

        addDepartmentButton.disabled =
            !university || busy;

        renderDepartments();

        if (!university) {
            return;
        }

        try {

            const result = await requestJSON(
                `${API}/universiteler/${university.id}/bolumler`
            );

            if (requestId !== departmentRequestId) {
                return;
            }

            departments = result;
            renderDepartments();

        } catch (error) {

            if (requestId !== departmentRequestId) {
                return;
            }

            setFeedback(error.message, true);
        }
    }

    async function loadUniversities(
            preferredId = null) {

        const result = await requestJSON(
            `${API}/universiteler`
        );

        universities = result;

        const workspaceUniversity =
            document.getElementById("admUniversity")
                ?.value?.trim() || "";

        const preferred = universities.find(
            university => university.id === preferredId
        );

        const workspaceMatch = universities.find(
            university =>
                university.name === workspaceUniversity
        );

        const current = universities.find(
            university =>
                university.id === selectedUniversityId
        );

        selectedUniversityId =
            preferred?.id ??
            current?.id ??
            workspaceMatch?.id ??
            universities[0]?.id ??
            null;

        renderUniversities();
        await loadDepartments();
    }

    function setBusy(value) {

        busy = value;

        addUniversityButton.disabled = value;

        addDepartmentButton.disabled =
            value || !selectedUniversityId;

        universityForm.querySelectorAll(
            "input, button"
        ).forEach(element => {
            element.disabled = value;
        });

        departmentForm.querySelectorAll(
            "input, button"
        ).forEach(element => {
            element.disabled = value;
        });

        closeButton.disabled = value;
    }

    // OPEN AND CLOSE

    openButton.addEventListener("click", async () => {

        dialog.showModal();

        hideForms();
        setFeedback("Veriler yükleniyor...");

        try {
            await loadUniversities();
            setFeedback("");
        } catch (error) {
            setFeedback(error.message, true);
        }
    });

    closeButton.addEventListener("click", () => {
        if (!busy) {
            dialog.close();
        }
    });

    dialog.addEventListener("cancel", event => {
        if (busy) {
            event.preventDefault();
        }
    });

    dialog.addEventListener("close", () => {
        hideForms();
        setFeedback("");
    });

    // SHOW INLINE UNIVERSITY FORM

    addUniversityButton.addEventListener("click", () => {
        departmentForm.hidden = true;
        universityForm.hidden = false;
        universityNameInput.focus();
    });

    cancelUniversityButton.addEventListener("click", () => {
        universityForm.hidden = true;
        universityForm.reset();
    });

    // SHOW INLINE DEPARTMENT FORM

    addDepartmentButton.addEventListener("click", () => {

        if (!selectedUniversityId) {
            return;
        }

        universityForm.hidden = true;
        departmentForm.hidden = false;
        departmentNameInput.focus();
    });

    cancelDepartmentButton.addEventListener("click", () => {
        departmentForm.hidden = true;
        departmentForm.reset();
    });

    // CREATE UNIVERSITY

    universityForm.addEventListener(
        "submit",
        async event => {

            event.preventDefault();

            if (busy) {
                return;
            }

            const name = clean(universityNameInput.value);

            if (!name || name.length > 160) {
                setFeedback(
                    "Geçerli bir üniversite adı girin.",
                    true
                );
                return;
            }

            setBusy(true);
            setFeedback("Üniversite kaydediliyor...");

            try {

                const created = await requestJSON(
                    `${API}/universiteler`,
                    "POST",
                    { name }
                );

                universityForm.hidden = true;
                universityForm.reset();

                window.dispatchEvent(
                    new CustomEvent(
                        "labzimmet:academic-created",
                        {
                            detail: {
                                kind: "university",
                                record: created
                            }
                        }
                    )
                );

                await loadUniversities(created.id);

                setFeedback(
                    `${created.name} başarıyla kaydedildi.`
                );

            } catch (error) {

                setFeedback(error.message, true);

            } finally {

                setBusy(false);
            }
        }
    );

    // CREATE DEPARTMENT

    departmentForm.addEventListener(
        "submit",
        async event => {

            event.preventDefault();

            if (busy || !selectedUniversityId) {
                return;
            }

            const name = clean(departmentNameInput.value);

            if (!name || name.length > 160) {
                setFeedback(
                    "Geçerli bir bölüm adı girin.",
                    true
                );
                return;
            }

            const universityId = selectedUniversityId;

            setBusy(true);
            setFeedback("Bölüm kaydediliyor...");

            try {

                const created = await requestJSON(
                    `${API}/universiteler/${universityId}/bolumler`,
                    "POST",
                    { name }
                );

                departmentForm.hidden = true;
                departmentForm.reset();

                window.dispatchEvent(
                    new CustomEvent(
                        "labzimmet:academic-created",
                        {
                            detail: {
                                kind: "department",
                                universityId,
                                record: created
                            }
                        }
                    )
                );

                await loadDepartments();

                setFeedback(
                    `${created.name} başarıyla kaydedildi.`
                );

            } catch (error) {

                setFeedback(error.message, true);

            } finally {

                setBusy(false);
            }
        }
    );

});
