//Notification bell + pop-up alerts (used on every page)
//used ai partially
(async function () {
    const nav = document.querySelector('nav');
    const me = await fetch('/api/me');
    if (!me.ok) {                                        // signed out: just a Sign in link
        nav.insertAdjacentHTML('beforeend', '<a class="nav-account" href="login.html">Sign in</a>');
        return;
    }
    const user = await me.json();
    const key = `lastSeenAlert-${user.username}`;        // newest alert this user has opened
    const shown = new Set();
    let first = true;

    // Signed-in user, bell and Sign out in the nav bar
    nav.insertAdjacentHTML('beforeend', `
        <div class="nav-account">
            <span class="nav-user"></span>
            <div class="bell-wrap">
                <button type="button" class="bell" aria-label="Notifications"><span class="material-symbols-outlined">notifications</span></button>
                <span class="bell-count" hidden></span>
                <article class="notif-panel" hidden></article>
            </div>
            <button type="button" class="nav-btn">Sign out</button>
        </div>`);
    nav.querySelector('.nav-user').textContent = `${user.username} (${user.role})`;
    nav.querySelector('.nav-btn').addEventListener('click', async () => {
        await fetch('/api/logout', { method: 'POST' });
        location.href = 'login.html';
    });
    const bell = document.querySelector('.bell'), count = document.querySelector('.bell-count'), panel = document.querySelector('.notif-panel');

    async function check() {
        const alerts = await (await fetch('/api/alerts')).json();   // newest first
        const lastSeen = Number(localStorage.getItem(key) || 0);
        const unread = alerts.filter(a => Number(a.id) > lastSeen);

        count.textContent = unread.length;
        count.hidden = unread.length === 0;

        panel.innerHTML = '<header><strong>Notifications</strong></header>';
        for (const a of alerts) {
            const item = document.createElement('div');
            item.className = Number(a.id) > lastSeen ? 'notif-item unread' : 'notif-item';
            item.innerHTML = '<strong></strong><p></p>';
            item.querySelector('strong').textContent = a.title;
            item.querySelector('p').textContent = a.message;
            panel.append(item);
        }
        if (alerts.length === 0) panel.insertAdjacentHTML('beforeend', '<p class="notif-item">No alerts yet.</p>');

        // Pop up unread alerts on first load, then any new ones
        for (const a of (first ? unread.slice(0, 3) : alerts.filter(a => !shown.has(a.id)))) popUp(a);
        alerts.forEach(a => shown.add(a.id));
        first = false;
        return alerts;
    }

    function popUp(a) {
        const toast = document.createElement('article');
        toast.className = 'portal-toast';
        toast.innerHTML = '<strong></strong><p></p>';
        toast.querySelector('strong').textContent = a.title;
        toast.querySelector('p').textContent = a.message;
        let box = document.querySelector('.toasts');
        if (!box) document.body.append(box = Object.assign(document.createElement('div'), { className: 'toasts' }));
        box.append(toast);
        setTimeout(() => toast.remove(), 8000);
    }

    // Opening the bell marks everything as read
    bell.addEventListener('click', async e => {
        e.stopPropagation();
        panel.hidden = !panel.hidden;
        if (!panel.hidden) {
            const alerts = await check();
            if (alerts.length) localStorage.setItem(key, Math.max(...alerts.map(a => Number(a.id))));
            count.hidden = true;
        }
    });
    document.addEventListener('click', e => { if (!e.target.closest('.bell-wrap')) panel.hidden = true; });

    window.portalCheck = check;       // the home page calls this after posting an alert
    check();
    setInterval(check, 15000);        // look for new alerts every 15 seconds
})();
