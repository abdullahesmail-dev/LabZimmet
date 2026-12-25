/* Student reservations. Filters are local. The existing forms submit to Spring. */
(() => {
    'use strict';
    const one = (root, selector) => root.querySelector(selector);
    const all = (root, selector) => Array.from(root.querySelectorAll(selector));
    const main = one(document, '[data-rz-root]') || one(document, 'main');
    const title = main && one(main, 'h1');
    if (!title || !one(document, '#rz-tools')) return;
    const clone = id => document.getElementById(id).content.cloneNode(true);
    const text = el => (el ? el.textContent : '').replace(/\s+/g, ' ').trim();
    const key = str => str.toLocaleLowerCase('tr-TR').normalize('NFC').replace(/\s+/g, ' ').trim();
    const mark = (el, name) => { if (el) el.setAttribute('data-rz-' + name, ''); };
    const simplify = el => mark(el, 'simple');
    const icon = id => {
        const ns = 'http://www.w3.org/2000/svg';
        const svg = document.createElementNS(ns, 'svg');
        svg.setAttribute('class', 'rz-icon');
        svg.setAttribute('aria-hidden', 'true');
        const use = document.createElementNS(ns, 'use');
        use.setAttribute('href', '#rz-' + id);
        svg.append(use);
        return svg;
    };
    const catalog = clone('rz-jump').firstElementChild;
    const flatten = (start, end) => {
        for (let el = start; el && el !== end && el !== document.body; el = el.parentElement) {
            if (el.matches('main,form,dialog,[role=dialog],[hidden]')) break;
            mark(el, 'flat');
        }
    };
    function header() {
        const home = all(document, 'a[href]').find(a => key(text(a)).replace(/\s/g, '') === 'labzimmet');
        const current = all(document, 'a[href]').find(a => !main.contains(a) && key(text(a)) === 'rezervasyonlarım');
        if (!home || !current || main.contains(home)) return;
        let row = home.parentElement;
        while (row && !row.contains(current)) row = row.parentElement;
        if (!row || row.contains(main) || row === document.body) return;
        const top = row.closest('header') || row;
        mark(top, 'top');
        mark(row, 'head');
        mark(home, 'logo');
        if (current.parentElement !== row) mark(current.parentElement, 'nav');
        mark(current, 'current');
        current.setAttribute('aria-current','page');
        const account = one(row, '[class*="user-name"], [class*="user-pill"], [class*="user-badge"], [class*="profile-name"], [class*="user-chip"], [class*="student-name"], [class*="account-name"]');
        if (!account || account.querySelector('form,a,button') || account.matches('a,button')) return;
        const name = text(account);
        if (!name || name.includes('@') || /çıkış/i.test(name)) return;
        const parts = name.split(' ');
        mark(account,'user');
        account.dataset.initials = (parts[0][0] + (parts.length > 1 ? parts[parts.length-1][0] : '')).toLocaleUpperCase('tr-TR');
        const label = [account,...all(account,'span,strong,b')].find(el =>
            text(el)===name && Array.from(el.children).every(c=>c.tagName.toLowerCase()==='svg'));
        if (parts.length>1 && label) {
            account.title = name;
            account.setAttribute('aria-label',name);
            label.textContent = parts[0] + ' ' + parts[parts.length-1][0].toLocaleUpperCase('tr-TR') + '.';
        }
    }
    function layout() {
        header();
        mark(main,'main');
        flatten(title.parentElement, main);
        const line = document.createElement('div');
        mark(line,'heading');
        title.before(line);
        line.append(title, catalog);
        for (const item of all(main, 'p,h2,h3,span,small,a,div')) {
            if (item.contains(title) || line.contains(item) || item.closest('form,dialog,[data-rz-item]')) continue;
            const t = key(text(item));
            if (/^(labzimmet\s*\/\s*rezervasyonlar(ım)?|rezervasyon taleplerim|ekipman taleplerinizi ve rezervasyon durumlarını buradan takip edebilirsiniz\.?)$/.test(t)) simplify(item);
            if (/^ekipmanları gör\s*[→›➜]?$/.test(t) && item.matches('a')) simplify(item);
            if (t === 'rezervasyon talebiniz oluşturuldu.' && item.children.length === 0) {
                mark(item,'notice');
                item.setAttribute('role','status');
                setTimeout(()=>{if (key(text(item))===t) item.hidden=true;},5000);
            }
        }
        for (const el of all(main,'div,section,header').reverse()) {
            if (el.children.length && Array.from(el.children).every(c=>c.hasAttribute('data-rz-simple'))
                && !Array.from(el.childNodes).some(n=>n.nodeType===3 && text(n))) simplify(el);
        }
    }
    function toneFor(state) {
        const value = key(state);
        if (/bekle|pending/.test(value)) return 'pending';
        if (/iptal|redded|rejected|cancel|süresi dol|expired/.test(value)) return 'negative';
        if (/iade edildi|geri alındı|tamamlandı|returned|completed/.test(value)) return 'returned';
        if (/öğrencide|onaylandı|teslim edildi|kullanımda|zimmet|approved|checked_out|gecik/.test(value)) return 'active';
        return 'other';
    }
    function record(card) {
        const nodes = all(card, 'h2,h3,h4,h5,p,b,small,span,strong,time,div,dt,dd,label,em')
            .filter(el => !el.closest('form,dialog,button,template,[data-rz-source],[role=dialog]'));
        const label = regex => nodes.find(el => regex.test(text(el)));
        const id = label(/^RZ\s*[-–]\s*\d+$/i);
        const name = one(card,'[data-rz-name]') || nodes.find(el => el.matches('h3,h4,h2,h5') && el !== id);
        const state = nodes.find(el => text(el) && text(el).length < 48 &&
            /badge|status|state|durum/i.test(el.className) && toneFor(text(el)) !== 'other')
            || nodes.find(el=>/^(beklemede|onay bekliyor|onaylandı|iade edildi|teslim edildi|öğrencide|iptal edildi|reddedildi|tamamlandı|kullanımda|gecikmiş|zimmette|süresi doldu)$/.test(key(text(el))))
            || one(card,'[data-rz-status]');
        const dates = nodes.filter(el => /^\d{1,2}[./-]\d{1,2}[./-]\d{4}$/.test(text(el))
            && !Array.from(el.children).some(child => text(child)===text(el)));
        const first = one(card,'[data-rz-start]') || dates[0];
        const last = one(card,'[data-rz-end]') || dates[1];
        const src = one(card,'[data-rz-source]');
        const code = text(id).replace(/\s/g,'') || (src && src.dataset.number ? 'RZ-' + src.dataset.number : '');
        const tone = toneFor(text(state));
        const group = tone==='negative'||tone==='returned' ? 'past' : tone;
        const num = Number(code.replace(/\D/g,''));
        return {card, name, state, first, last, src, code, id, tone, group, num};
    }
    function picture(box, img, name) {
        const fallback = () => {
            const svg = icon('active');
            svg.classList.add('rz-fallback');
            box.textContent = '';
            box.append(svg);
        };
        if (!img) {fallback();return;}
        box.textContent = '';
        const photo = document.createElement('img');
        photo.alt = name;
        photo.loading = 'lazy';
        photo.addEventListener('error', fallback, {once:true});
        photo.src = img;
        box.append(photo);
    }
    // Drop only duplicated display text. Preserve every form, dialog, field and server notice.
    function clean(item) {
        const {card,id,state,name,first,last} = item;
        const protectedNodes = 'form,input,button,select,textarea,details,dialog,a,[role=dialog],[role=alert],[aria-live]';
        const redundant = /^(başlangıç tarihi|bitiş tarihi|teslim alma tarihi|iade tarihi|rezervasyon iptal edildi\.?|cihaz iade edildi\.?|talep laboratuvar sorumlusunun onayını bekliyor\.?)$/;
        const data = new Set([id,state,name,first,last]);
        for (const el of all(card, '*').reverse()) {
            if (el.closest(protectedNodes + ',[data-rz-source]') || one(el,protectedNodes)) continue;
            if (data.has(el) || redundant.test(key(text(el)))) simplify(el);
            else if (el.children.length && Array.from(el.children).every(child => child.hasAttribute('data-rz-simple') || child.tagName==='SVG')
                && !Array.from(el.childNodes).some(n => n.nodeType===3 && text(n))) simplify(el);
            else if (el.matches('p') && text(el)) el.classList.add('rz-extra');
        }
    }
    function actions(item) {
        const card = item.card;
        const controls = all(card,'button,a,input[type=submit],summary,label').filter(el=>
            !el.closest('dialog,[role=dialog]') && !el.closest('form')?.querySelector('input[type=date]'));
        const find = re => controls.find(el => re.test(key(text(el) || el.value || '')));
        const edit = find(/tarihleri düzenle|tarihleri değiştir/);
        const cancel = find(/^iptal et$|^talebi iptal et$/);
        if (edit) {
            edit.classList.add('rz-edit');
            if (!edit.matches('input') && !one(edit,'svg')) edit.prepend(icon('pen'));
        }
        if (cancel) cancel.classList.add('rz-cancel');
        // Retain original form ancestry, listeners and CSRF fields.
        const direct = el => {while (el && el.parentElement !== card) el=el.parentElement;return el;};
        const blocks = Array.from(new Set([edit, cancel].filter(Boolean).map(direct)));
        if (blocks.length) {
            const existing = blocks.length===1 && blocks[0].matches('section,div,footer')
                && !one(blocks[0],'input[type=date],dialog,[role=dialog]');
            const row = existing ? blocks[0] : document.createElement('div');
            row.classList.add('rz-foot');
            if (!existing) {
                blocks[0].before(row);
                for (const block of blocks) {
                    if (block!==edit && block!==cancel && !block.matches('form') &&
                        !one(block,'input[type=date],dialog')) mark(block,'action-wrap');
                    row.append(block);
                }
            }
            all(row,'form').filter(f=>!one(f,'input[type=date]')).forEach(f=>mark(f,'inline'));
        } else {
            const row=document.createElement('div');
            row.className='rz-foot';
            const link=document.createElement('a');
            link.className='rz-view';
            link.href=catalog.href;
            link.append('Ekipmanı Gör ',icon('arrow'));
            link.setAttribute('aria-label',text(item.name)+' ekipmanını gör');
            row.append(link);
            card.append(row);
            item.link=link;
        }
        all(card,'input[type=date]').forEach(field=>{
            if (field.closest('dialog,[role=dialog]')) return;
            const form=field.closest('form');
            if (form && card.contains(form)) form.classList.add('rz-panel');
        });
    }
    function display(item) {
        const {card,code,first,last,state,name,tone,src} = item;
        mark(card,'card');
        if (!code || !text(name) || !text(first) || !text(last) || !text(state)) return;
        const details=clone('rz-overview');
        one(details,'.rz-code').textContent = code;
        one(details,'.rz-name').textContent = text(name);
        const badge=one(details,'.rz-state');
        if (tone!=='other') badge.append(icon(tone));
        badge.append(text(state));
        card.dataset.tone = tone;
        const dates = all(details,'strong');
        dates[0].textContent = text(first);
        dates[1].textContent = text(last);
        item.box=one(details,'.rz-image');
        const photo = src && one(src,'img');
        picture(item.box,photo && photo.getAttribute('src'),text(name));
        item.eid=src && src.dataset.equipment;
        item.fromCatalog = !src || !src.hasAttribute('data-direct');
        clean(item);
        actions(item);
        card.prepend(details);
        if (item.link && item.eid) item.link.hash='rz-ekipman-'+item.eid;
    }
    // Some older DTOs only expose an equipment name. Resolve these in a single same-origin read.
    async function loadPhotos(items) {
        const missing=items.filter(i=>i.fromCatalog && i.box);
        if (!missing.length || new URL(catalog.href).origin!==location.origin) return;
        try {
            const response=await fetch(catalog.href,{credentials:'same-origin',mode:'same-origin'});
            if (!response.ok || !response.headers.get('content-type')?.includes('text/html')) return;
            const doc=new DOMParser().parseFromString(await response.text(),'text/html');
            const products=all(doc,'.lz-product[data-id]');
            for (const i of missing) {
                const match=products.filter(el=>i.eid ? el.dataset.id===i.eid : key(text(one(el,'h3')))===key(text(i.name)));
                if (match.length!==1) continue;
                const photo=one(match[0],'.lz-product-media img');
                const eid=match[0].dataset.id;
                if (i.link && /^\d+$/.test(eid)) i.link.hash='rz-ekipman-'+eid;
                if (!photo || !photo.getAttribute('src')) continue;
                const url=new URL(photo.getAttribute('src'),response.url);
                if (url.origin===location.origin) picture(i.box,url.href,text(i.name));
            }
        } catch (_) { /* Offline: the accessible card and actions stay in place. */ }
    }
    function tools(items, grid) {
        const controls=clone('rz-tools');
        const tabs=all(controls,'[data-group]');
        const sort=one(controls,'select');
        const none=one(controls,'.rz-none');
        let group='all';
        function show() {
            let count=0;
            for (const tab of tabs) tab.setAttribute('aria-pressed',String(tab.dataset.group===group));
            for (const i of items) {
                i.card.hidden = group!=='all' && i.group!==group;
                if (!i.card.hidden) count++;
            }
            none.hidden=count!==0;
        }
        function order() {
            const factor=sort.value==='old'?1:-1;
            const ordered=items.slice().sort((a,b)=>factor*(a.num-b.num));
            ordered.forEach(i=>grid.append(i.card));
        }
        for (const tab of tabs) {
            const k=tab.dataset.group;
            const count=items.filter(i=>k==='all' || i.group===k).length;
            one(tab,'span').textContent=String(count);
            if (k==='active') tab.hidden=count===0;
            tab.addEventListener('click',()=>{group=k;show();});
        }
        sort.addEventListener('change',order);
        grid.before(controls);
        order();
        show();
    }
    function init() {
        layout();
        const cards=all(main,'[data-rz-item]');
        if (!cards.length) return;
        const grid=cards[0].parentElement;
        if (cards.some(card=>card.parentElement!==grid)) return;
        let list=grid;
        if (grid===main || grid.contains(title)) {
            list=document.createElement('div');
            cards[0].before(list);
            cards.forEach(card=>list.append(card));
        } else flatten(grid.parentElement,main);
        mark(list,'grid');
        const items=cards.map(record);
        items.forEach(display);
        tools(items,list);
        loadPhotos(items);
    }
    if (document.readyState==='loading') document.addEventListener('DOMContentLoaded',init,{once:true});
    else init();
})();
