
"use strict";

document.addEventListener("DOMContentLoaded", () => {

    // ========================================
    // DOM ELEMENTS
    // ========================================

    const searchForm =
        document.getElementById("lzSearchForm");

    const searchInput =
        document.getElementById("equipmentSearch");

    const statusFilter =
        document.getElementById("lzStatusFilter");

    const cards = [
        ...document.querySelectorAll(".lz-product")
    ];

    const resultCount =
        document.getElementById("lzResultCount");

    const emptyState =
        document.getElementById("lzEmptyState");

    const menuDialog =
        document.getElementById("lzMenuDialog");

    const menuButton =
        document.getElementById("lzMenuButton");

    const loginDialog =
        document.getElementById("lzLoginDialog");

    const registerDialog =
        document.getElementById("lzRegisterDialog");

    const detailsDialog =
        document.getElementById("lzDetailsDialog");

    const authButton =
        document.getElementById("lzAuthButton");

    const loginForm =
        document.getElementById("lzLoginForm");

    const bookingForm =
        document.getElementById("lzBookingForm");

    const bookingFeedback =
        document.getElementById("lzBookingFeedback");

    const showBooking =
        document.getElementById("lzShowBooking");

    const busyHint =
        document.getElementById("lzBusyHint");

    const startDate =
        document.getElementById("lzStartDate");

    const endDate =
        document.getElementById("lzEndDate");

    const bookingEquipmentId =
        document.getElementById("lzBookingEquipmentId");

    // Authentication is managed by Spring Security.
    const signedIn =
        document.body.dataset.signedIn === "true";

    let activeCard = null;
    let pendingReservationResumeUrl = null;

    // ========================================
    // SEARCH NORMALIZATION
    // ========================================

    function normalized(text) {
        return String(text ?? "")
            .toLocaleLowerCase("tr-TR")
            .trim();
    }

    // ========================================
    // CATALOG SEARCH AND FILTER
    // ========================================

    function updateCatalog() {

        const query = normalized(searchInput.value);
        const status = statusFilter.value;

        let visible = 0;

        cards.forEach(card => {

            const matchesSearch =
                normalized(card.dataset.search)
                    .includes(query);

            const matchesStatus =
                status === "all" ||
                card.dataset.status === status;

            const matches =
                matchesSearch && matchesStatus;

            card.hidden = !matches;

            if (matches) {
                visible += 1;
            }
        });

        resultCount.textContent =
            `${visible} cihaz listeleniyor`;

        emptyState.hidden = visible !== 0;
    }

    searchForm.addEventListener("submit", event => {
        event.preventDefault();
    });

    searchInput.addEventListener(
        "input",
        updateCatalog
    );

    statusFilter.addEventListener(
        "change",
        updateCatalog
    );

    // ========================================
    // CLEAR FILTERS
    // ========================================

    document.getElementById("lzClearFilters")
        .addEventListener("click", () => {

            searchInput.value = "";
            statusFilter.value = "all";

            updateCatalog();
            searchInput.focus();
        });

    // ========================================
    // SIDE MENU
    // ========================================

    menuButton.addEventListener("click", () => {

        menuDialog.showModal();

        menuButton.setAttribute(
            "aria-expanded",
            "true"
        );
    });

    document.getElementById("lzCloseMenu")
        .addEventListener("click", () => {
            menuDialog.close();
        });

    menuDialog.addEventListener("close", () => {

        menuButton.setAttribute(
            "aria-expanded",
            "false"
        );

        menuButton.focus();
    });

    menuDialog.addEventListener("click", event => {

        const rect =
            menuDialog.getBoundingClientRect();

        const outside =
            event.clientX < rect.left ||
            event.clientX > rect.right ||
            event.clientY < rect.top ||
            event.clientY > rect.bottom;

        if (outside) {
            menuDialog.close();
        }
    });

    // ========================================
    // LOGIN MODAL
    // ========================================

    function showLogin() {

        if (registerDialog.open) {
            registerDialog.close();
        }

        loginForm.reset();

        const currentParams = new URLSearchParams(
            window.location.search
        );
        const redirectInput = document.getElementById(
            "lzReservationRedirect"
        );

        if (redirectInput && pendingReservationResumeUrl) {
            redirectInput.value = pendingReservationResumeUrl;
        } else if (
            redirectInput &&
            currentParams.has("resumeReservation")
        ) {
            redirectInput.value =
                "/ekipmanlar?resumeReservation"
                + `&equipmentId=${encodeURIComponent(
                    currentParams.get("equipmentId") || ""
                )}`;

            if (currentParams.has("startDate")) {
                redirectInput.value += `&startDate=${encodeURIComponent(
                    currentParams.get("startDate") || ""
                )}`;
            }

            if (currentParams.has("endDate")) {
                redirectInput.value += `&endDate=${encodeURIComponent(
                    currentParams.get("endDate") || ""
                )}`;
            }
        }

        if (!loginDialog.open) {
            loginDialog.showModal();
        }

        document.getElementById("lzEmail").focus();
    }

    // ========================================
    // REGISTRATION MODAL
    // ========================================

    function showRegister() {

        if (loginDialog.open) {
            loginDialog.close();
        }

        if (!registerDialog.open) {
            registerDialog.showModal();
        }

        document.getElementById(
            "lzRegisterName"
        ).focus();
    }

    document.getElementById("lzOpenRegister")
        .addEventListener("click", showRegister);

    document.getElementById("lzBackToLogin")
        .addEventListener("click", showLogin);

    authButton.addEventListener(
        "click",
        showLogin
    );

    // ========================================
    // EQUIPMENT DETAILS
    // ========================================

    function showDetails(card) {

        activeCard = card;

        const title =
            card.querySelector("h3")
                .textContent.trim();

        const productImage =
            card.querySelector("img");

        const available =
            card.dataset.status === "available";

        const realEquipment =
            /^[1-9]\d*$/.test(card.dataset.id || "");

        const bookable =
            realEquipment &&
            card.dataset.bookable === "true" &&
            Number(card.dataset.totalCount) > 0;

        const statusElement =
            document.getElementById("lzDetailsStatus");

        const detailsImage =
            document.getElementById("lzDetailsImage");

        document.getElementById("lzDetailsTitle")
            .textContent = title;

        document.getElementById(
            "lzDetailsDescription"
        ).textContent = card.dataset.description;

        // PRODUCT IMAGE
        if (productImage) {

            detailsImage.src =
                productImage.getAttribute("src");

            detailsImage.alt =
                productImage.alt;

            detailsImage.hidden = false;

        } else {

            detailsImage.removeAttribute("src");
            detailsImage.alt = "";
            detailsImage.hidden = true;
        }

        detailsImage.classList.toggle(
            "lz-photo-scene",
            Boolean(
                productImage &&
                productImage.classList.contains(
                    "lz-photo-scene"
                )
            )
        );

        // PRODUCT STATUS
        if (realEquipment) {
            const availableCount =
                Number(card.dataset.availableCount || 0);
            const totalCount =
                Number(card.dataset.totalCount || 0);

            statusElement.textContent = totalCount === 0
                ? "Stokta yok"
                : availableCount > 0
                    ? `Bugün uygun: ${availableCount} / ${totalCount}`
                    : `Bugün uygun değil: 0 / ${totalCount}`;
        } else {
            statusElement.textContent = available
                ? "Mevcut (örnek)"
                : "Kullanımda (örnek)";
        }

        statusElement.className =
            "lz-availability";

        if (realEquipment) {
            statusElement.classList.add(
                Number(card.dataset.availableCount || 0) > 0
                    ? "is-available"
                    : "is-busy"
            );
        } else {

            statusElement.classList.add(
                available
                    ? "is-available"
                    : "is-busy"
            );
        }

        // RESET BOOKING FORM
        bookingForm.reset();
        bookingForm.hidden = true;

        bookingFeedback.hidden = true;
        bookingFeedback.classList.remove(
            "is-error"
        );

        bookingFeedback.replaceChildren();

        // Demo cards cannot create real reservations.
        showBooking.disabled = !bookable;

        busyHint.hidden = bookable;

        if (!bookable && realEquipment) {
            busyHint.textContent =
                "Bu ekipman türü için fiziksel cihaz bulunmuyor.";
        } else if (!bookable) {

            busyHint.textContent =
                "Bu örnek cihazla gerçek rezervasyon oluşturulamaz. " +
                "Önce veritabanına ekipman eklenmelidir.";
        }

        bookingEquipmentId.value =
            bookable ? card.dataset.id : "";

        detailsDialog.showModal();
    }

    // ========================================
    // EQUIPMENT CARD BUTTONS
    // ========================================

    cards.forEach(card => {

        const button =
            card.querySelector(".lz-product-action");

        button.addEventListener("click", () => {
            showDetails(card);
        });
    });

    // ========================================
    // CLOSE MODALS
    // ========================================

    document.querySelectorAll(
        "[data-close-dialog]"
    ).forEach(button => {

        button.addEventListener("click", () => {

            const dialogId =
                button.dataset.closeDialog;

            document.getElementById(
                dialogId
            ).close();
        });
    });

    // ========================================
    // LOCAL DATE
    // ========================================

    function localDateToday() {

        const now = new Date();

        const year =
            now.getFullYear();

        const month =
            String(now.getMonth() + 1)
                .padStart(2, "0");

        const day =
            String(now.getDate())
                .padStart(2, "0");

        return `${year}-${month}-${day}`;
    }

    // ========================================
    // OPEN BOOKING FORM
    // ========================================

    showBooking.addEventListener("click", () => {

        // Only real H2 equipment with physical units may be booked.
        if (
            !activeCard ||
            activeCard.dataset.bookable !== "true" ||
            Number(activeCard.dataset.totalCount) < 1 ||
            !/^[1-9]\d*$/.test(
                activeCard.dataset.id || ""
            )
        ) {
            return;
        }

        // User must be authenticated.
        if (!signedIn) {

            detailsDialog.close();
            pendingReservationResumeUrl =
                "/ekipmanlar?resumeReservation"
                + `&equipmentId=${encodeURIComponent(
                    activeCard.dataset.id
                )}`;
            showLogin();

            return;
        }

        // Use the real equipment ID from H2.
        bookingEquipmentId.value =
            activeCard.dataset.id;

        bookingForm.hidden = false;
        bookingFeedback.hidden = true;

        bookingFeedback.replaceChildren();

        const today = localDateToday();

        startDate.min = today;
        endDate.min = today;

        startDate.focus();
    });

    // ========================================
    // UPDATE END DATE
    // ========================================

    startDate.addEventListener("change", () => {

        endDate.min =
            startDate.value || localDateToday();

        if (
            endDate.value &&
            endDate.value < startDate.value
        ) {
            endDate.value = "";
        }
    });

    // ========================================
    // REAL RESERVATION SUBMISSION
    // ========================================

    bookingForm.addEventListener("submit", event => {

        if (!bookingForm.reportValidity()) {

            event.preventDefault();
            return;
        }

        const datesValid =
            startDate.value >= localDateToday() &&
            endDate.value >= startDate.value;

        const idValid =
            /^[1-9]\d*$/.test(
                bookingEquipmentId.value
            );

        if (
            !datesValid ||
            !idValid ||
            !signedIn
        ) {

            event.preventDefault();

            bookingFeedback.classList.add(
                "is-error"
            );

            bookingFeedback.hidden = false;

            bookingFeedback.textContent =
                "Geçerli bir cihaz ve teslim alma/iade tarihleri seçin.";

            return;
        }

        // Do NOT preventDefault here.
        // Browser sends POST /rezervasyonlar
        // with session cookie and CSRF token.

        const submitButton =
            bookingForm.querySelector(
                'button[type="submit"]'
            );

        if (submitButton) {
            submitButton.disabled = true;
        }
    });

    // ========================================
    // LOGIN / REGISTRATION REDIRECTS
    // ========================================

    function handleLoginError() {

        const params =
            new URLSearchParams(
                window.location.search
            );

        if (params.has("registerError")) {

            showRegister();
            return;
        }

        if (
            params.has("loginError") ||
            params.has("registered")
        ) {
            showLogin();
        }
    }

    function handleReservationResume() {

        const params = new URLSearchParams(
            window.location.search
        );

        if (!params.has("resumeReservation")) {
            return;
        }

        if (!signedIn) {
            showLogin();
            return;
        }

        const equipmentId = params.get("equipmentId");
        const card = cards.find(item =>
            item.dataset.id === equipmentId &&
            item.dataset.bookable === "true"
        );

        if (!card) {
            return;
        }

        showDetails(card);
        showBooking.click();

        const resumedStartDate = params.get("startDate");
        const resumedEndDate = params.get("endDate");

        if (resumedStartDate) {
            startDate.value = resumedStartDate;
            endDate.min = resumedStartDate;
        }

        if (resumedEndDate) {
            endDate.value = resumedEndDate;
        }
    }

    
    updateCatalog();
    handleLoginError();
    handleReservationResume();

});
