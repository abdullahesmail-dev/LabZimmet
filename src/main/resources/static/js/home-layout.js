(() => {
    'use strict';

    const bar = document.querySelector('[data-lz-home-bar]');
    const intro = document.querySelector('[data-lz-home-copy]');
    const left = document.querySelector('[data-lz-home-intro-label]');
    const right = document.querySelector('[data-lz-home-card-label]');
    const card = document.querySelector('[data-lz-home-card]');
    if (!bar || !intro || !left || !right || !card) return;

    // Preserve actual scrolling containers and only unblock horizontal clipping.
    for (let el = bar.parentElement; el && el !== document.documentElement; el = el.parentElement) {
        const style = getComputedStyle(el);
        if (style.overflowX === 'hidden' && style.overflowY === 'auto'
                && el.scrollHeight <= el.clientHeight + 1) {
            el.setAttribute('data-lz-clip-x', '');
        }
    }

    function textTop(label) {
        const range = document.createRange();
        range.selectNodeContents(label);
        return range.getBoundingClientRect().top;
    }

    function align() {
        // Measure the original position. Repeated resizes must not accumulate offsets.
        intro.style.removeProperty('--lz-copy-y');
        const a = intro.getBoundingClientRect();
        const b = card.getBoundingClientRect();
        const height = Math.ceil(bar.getBoundingClientRect().height);
        const sideBySide = a.width && b.width && (a.right <= b.left + 1 || b.right <= a.left + 1)
            && a.top < b.bottom && b.top < a.bottom;
        if (sideBySide && left.getClientRects().length && right.getClientRects().length) {
            const shift = textTop(right) - textTop(left);
            if (shift < -0.5) intro.style.setProperty('--lz-copy-y', shift + 'px');
        }
        document.documentElement.style.setProperty('--lz-bar-height', height + 'px');
    }

    align();
    window.addEventListener('resize', align);
    if (document.fonts) document.fonts.ready.then(align);
    if ('ResizeObserver' in window) {
        const observer = new ResizeObserver(align);
        [bar, intro, card, left, right].forEach(el => observer.observe(el));
    } else {
        window.addEventListener('load', align);
    }
})();
