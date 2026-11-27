
"use strict";

document.addEventListener("DOMContentLoaded", () => {

    const demoStorageKey =
        "labzimmet.demo.reservations.v1";

    const section =
        document.getElementById("lzCreatedSection");

    const list =
        document.getElementById("lzCreatedReservationList");

    if (!section || !list) {
        return;
    }

    // LOAD SAVED DEMO REQUESTS
    function loadDemoRequests() {

        try {

            const raw =
                sessionStorage.getItem(demoStorageKey);

            const parsed =
                raw ? JSON.parse(raw) : [];

            return Array.isArray(parsed) ? parsed : [];

        } catch (error) {
            return [];
        }
    }

    // FORMAT DATE FOR TURKISH DISPLAY
    function turkishDate(dateValue) {

        if (!/^\d{4}-\d{2}-\d{2}$/.test(dateValue)) {
            return "—";
        }

        const [year, month, day] =
            dateValue.split("-");

        return `${day}.${month}.${year}`;
    }

    // CREATE TEXT ELEMENT
    function addTextElement(
        parent,
        tagName,
        className,
        value
    ) {

        const element =
            document.createElement(tagName);

        if (className) {
            element.className = className;
        }

        element.textContent = value;

        parent.appendChild(element);

        return element;
    }

    // CREATE DATE FIELD
    function addDateField(parent, label, date) {

        const field =
            document.createElement("div");

        addTextElement(
            field,
            "span",
            "",
            label
        );

        addTextElement(
            field,
            "strong",
            "",
            turkishDate(date)
        );

        parent.appendChild(field);
    }

    // CREATE RESERVATION CARD
    function createReservationCard(request) {

        const article =
            document.createElement("article");

        article.className = "reservation-item";

        // CARD HEADER
        const top =
            document.createElement("div");

        top.className = "reservation-item-top";

        const titleGroup =
            document.createElement("div");

        addTextElement(
            titleGroup,
            "span",
            "reservation-code",
            request.id
        );

        addTextElement(
            titleGroup,
            "h3",
            "",
            request.equipmentName
        );

        top.appendChild(titleGroup);

        // STATUS
        addTextElement(
            top,
            "span",
            "reservation-status reservation-status--pending",
            "Beklemede"
        );

        article.appendChild(top);

        // RESERVATION DATES
        const dates =
            document.createElement("div");

        dates.className = "reservation-item-details";

        addDateField(
            dates,
            "Başlangıç tarihi",
            request.startDate
        );

        addDateField(
            dates,
            "Bitiş tarihi",
            request.endDate
        );

        article.appendChild(dates);

        // DEMO INFORMATION
        addTextElement(
            article,
            "p",
            "reservation-item-note",
            "Demo talebiniz oluşturuldu. " +
            "Laboratuvar sorumlusu onayı gerçek değildir."
        );

        return article;
    }

    // LOAD AND VALIDATE DEMO REQUESTS
    const requests = loadDemoRequests().filter(
        request =>

            request &&

            typeof request.id === "string" &&

            typeof request.equipmentName === "string" &&

            typeof request.startDate === "string" &&

            typeof request.endDate === "string"
    );

    // NO CREATED DEMO REQUESTS
    if (requests.length === 0) {
        return;
    }

    // DISPLAY CREATED REQUESTS
    requests.forEach(request => {

        list.appendChild(
            createReservationCard(request)
        );
    });

    section.hidden = false;

});
