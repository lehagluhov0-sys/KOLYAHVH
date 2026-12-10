(() => {
  "use strict";

  const STORAGE_KEY = "kolyahvh_visual_v2";
  const modules = [
    { id:"watermark", name:"Watermark", category:"Interface", description:"Логотип и подпись клиента", settings:[
      {type:"select",name:"Стиль",value:"Gradient",options:["Gradient","Minimal","Mono"]},
      {type:"checkbox",name:"Показывать версию",value:true}
    ]},
    { id:"array-list", name:"Array List", category:"Interface", description:"Список включённых элементов интерфейса", settings:[
      {type:"select",name:"Расположение",value:"Right",options:["Right","Left"]},
      {type:"range",name:"Прозрачность",min:30,max:100,step:5,value:85}
    ]},
    { id:"notifications", name:"Notifications", category:"Interface", description:"Всплывающие уведомления интерфейса", settings:[
      {type:"range",name:"Длительность",min:1,max:5,step:.5,value:2.5},
      {type:"checkbox",name:"Звуковой сигнал",value:false}
    ]},
    { id:"compact-layout", name:"Compact Layout", category:"Interface", description:"Компактное расположение панелей и карточек", settings:[
      {type:"range",name:"Интервал",min:4,max:16,step:1,value:8}
    ]},
    { id:"fps", name:"FPS Counter", category:"Render", description:"Вид счётчика кадров в макете HUD", settings:[
      {type:"checkbox",name:"Показывать подпись",value:true},
      {type:"select",name:"Формат",value:"FPS 240",options:["FPS 240","240 FPS"]}
    ]},
    { id:"coordinates", name:"Coordinates", category:"Render", description:"Формат строки координат в предпросмотре", settings:[
      {type:"select",name:"Формат",value:"XYZ",options:["XYZ","X / Y / Z","Compact"]},
      {type:"checkbox",name:"Показывать подпись",value:true}
    ]},
    { id:"time-display", name:"Time Display", category:"Render", description:"Вид часов и времени на экране", settings:[
      {type:"select",name:"Формат времени",value:"24-hour",options:["24-hour","12-hour"]},
      {type:"checkbox",name:"Показывать секунды",value:false}
    ]},
    { id:"world-clock", name:"World Clock", category:"World", description:"Демонстрационный индикатор времени мира", settings:[
      {type:"select",name:"Стиль",value:"Digital",options:["Digital","Minimal","Text"]}
    ]},
    { id:"menu-blur", name:"Menu Blur", category:"Misc", description:"Мягкий визуальный эффект фона меню", settings:[
      {type:"range",name:"Интенсивность",min:0,max:20,step:1,value:10}
    ]},
    { id:"ui-feedback", name:"UI Feedback", category:"Misc", description:"Визуальная обратная связь при нажатии", settings:[
      {type:"checkbox",name:"Подсветка действий",value:true}
    ]}
  ];

  const defaultProfiles = [
    { id:"default", name:"Default", subtitle:"Сбалансированное оформление", accent:"#a98bff", preset:"DEFAULT" },
    { id:"violet", name:"Violet Night", subtitle:"Более яркие фиолетовые акценты", accent:"#a98bff", preset:"VIOLET" }
  ];

  const state = {
    category:"Interface",
    enabled:new Set(["watermark","fps","coordinates","notifications"]),
    accent:"#a98bff",
    preferences:{ animations:true, glow:true, compact:false },
    hud:{ watermark:true, fps:true, keystrokes:true, arraylist:true, coordinates:true },
    hudScale:100,
    profiles:defaultProfiles.slice()
  };

  const $ = (selector, root=document) => root.querySelector(selector);
  const $$ = (selector, root=document) => Array.from(root.querySelectorAll(selector));

  function safeRead() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch (error) {
      return null;
    }
  }

  function saveState() {
    try {
      const snapshot = {
        enabled:Array.from(state.enabled),
        accent:state.accent,
        preferences:state.preferences,
        hud:state.hud,
        hudScale:state.hudScale,
        modules:modules.map(module => ({id:module.id,settings:module.settings}))
      };
      localStorage.setItem(STORAGE_KEY, JSON.stringify(snapshot));
    } catch (error) {
      showToast("Не удалось сохранить данные браузера");
    }
  }

  function loadState() {
    const saved = safeRead();
    if (!saved || typeof saved !== "object") return;
    if (Array.isArray(saved.enabled)) state.enabled = new Set(saved.enabled);
    if (typeof saved.accent === "string") state.accent = saved.accent;
    if (saved.preferences && typeof saved.preferences === "object") Object.assign(state.preferences,saved.preferences);
    if (saved.hud && typeof saved.hud === "object") Object.assign(state.hud,saved.hud);
    if (Number.isFinite(saved.hudScale)) state.hudScale = Math.min(125,Math.max(75,saved.hudScale));
    if (Array.isArray(saved.modules)) {
      saved.modules.forEach(savedModule => {
        const module = modules.find(item => item.id === savedModule.id);
        if (!module || !Array.isArray(savedModule.settings)) return;
        savedModule.settings.forEach(savedSetting => {
          const setting = module.settings.find(item => item.name === savedSetting.name);
          if (setting && setting.type === savedSetting.type) Object.assign(setting,savedSetting);
        });
      });
    }
  }

  let toastTimer = 0;
  function showToast(message) {
    const node = $("#toast");
    if (!node) return;
    node.textContent = message;
    node.classList.add("show");
    window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(() => node.classList.remove("show"),2200);
  }

  function hexToRgb(hex) {
    const clean = hex.replace("#","");
    const value = Number.parseInt(clean,16);
    return [(value >> 16) & 255,(value >> 8) & 255,value & 255].join(",");
  }

  function applyAccent(color) {
    state.accent = color;
    document.documentElement.style.setProperty("--accent",color);
    document.documentElement.style.setProperty("--accent-rgb",hexToRgb(color));
    $$(".theme-choice").forEach(button => button.classList.toggle("selected",button.dataset.color === color));
    saveState();
  }

  function applyPreferences() {
    document.body.classList.toggle("no-motion",!state.preferences.animations);
    document.body.classList.toggle("no-glow",!state.preferences.glow);
    document.body.classList.toggle("compact",state.preferences.compact);
    const ids = ["animations","glow","compact"];
    ids.forEach(id => {
      const input = $("#"+id);
      if (input) input.checked = !!state.preferences[id];
    });
  }

  function showPage(page) {
    $$(".page").forEach(node => node.classList.toggle("active",node.id === "page-"+page));
    $$(".nav-item").forEach(node => node.classList.toggle("active",node.dataset.page === page));
    const labels = {
      home:"OVERVIEW",
      clickgui:"CLICKGUI",
      hud:"HUD EDITOR",
      configs:"PROFILES",
      settings:"APPEARANCE",
      about:"ABOUT"
    };
    const crumb = $("#crumb-name");
    if (crumb) crumb.textContent = labels[page] || page.toUpperCase();
    window.scrollTo({top:0,behavior:state.preferences.animations ? "smooth" : "auto"});
  }

  function createSettingControl(setting,onChange) {
    const row = document.createElement("div");
    row.className = "modal-setting";
    const label = document.createElement("label");
    label.textContent = setting.name;

    if (setting.type === "range") {
      const output = document.createElement("output");
      output.textContent = setting.value;
      label.appendChild(output);
      const input = document.createElement("input");
      input.type = "range";
      input.min = String(setting.min);
      input.max = String(setting.max);
      input.step = String(setting.step);
      input.value = String(setting.value);
      input.addEventListener("input",() => {
        setting.value = Number(input.value);
        output.textContent = String(setting.value);
        onChange();
      });
      row.append(label,input);
    } else if (setting.type === "checkbox") {
      const input = document.createElement("input");
      input.type = "checkbox";
      input.checked = !!setting.value;
      input.addEventListener("change",() => {
        setting.value = input.checked;
        onChange();
      });
      label.appendChild(input);
      row.appendChild(label);
    } else if (setting.type === "select") {
      const select = document.createElement("select");
      setting.options.forEach(option => {
        const optionNode = document.createElement("option");
        optionNode.value = option;
        optionNode.textContent = option;
        select.appendChild(optionNode);
      });
      select.value = setting.value;
      select.addEventListener("change",() => {
        setting.value = select.value;
        onChange();
      });
      label.appendChild(select);
      row.appendChild(label);
    }
    return row;
  }

  function openSettings(module) {
    const root = $("#modal-root");
    root.innerHTML = "";
    const backdrop = document.createElement("div");
    backdrop.className = "modal-backdrop";
    const dialog = document.createElement("section");
    dialog.className = "modal";
    dialog.setAttribute("role","dialog");
    dialog.setAttribute("aria-modal","true");
    dialog.setAttribute("aria-labelledby","modal-title");

    const head = document.createElement("div");
    head.className = "modal-head";
    const headCopy = document.createElement("div");
    const title = document.createElement("h3");
    title.id = "modal-title";
    title.textContent = module.name;
    const subtitle = document.createElement("p");
    subtitle.textContent = "VISUAL COMPONENT / SETTINGS";
    headCopy.append(title,subtitle);
    const closeButton = document.createElement("button");
    closeButton.className = "modal-close";
    closeButton.type = "button";
    closeButton.textContent = "×";
    closeButton.setAttribute("aria-label","Закрыть");
    head.append(headCopy,closeButton);

    const content = document.createElement("div");
    module.settings.forEach(setting => content.appendChild(createSettingControl(setting,saveState)));

    const actions = document.createElement("div");
    actions.className = "modal-actions";
    const cancel = document.createElement("button");
    cancel.className = "button button-secondary";
    cancel.type = "button";
    cancel.textContent = "Закрыть";
    const done = document.createElement("button");
    done.className = "button button-primary";
    done.type = "button";
    done.textContent = "Готово";
    actions.append(cancel,done);
    dialog.append(head,content,actions);
    backdrop.appendChild(dialog);

    const close = () => {
      root.innerHTML = "";
      document.removeEventListener("keydown",onKeyDown);
    };
    const onKeyDown = event => {
      if (event.key === "Escape") close();
    };
    closeButton.addEventListener("click",close);
    cancel.addEventListener("click",close);
    done.addEventListener("click",() => { saveState(); close(); showToast("Параметры сохранены"); });
    backdrop.addEventListener("click",event => { if (event.target === backdrop) close(); });
    document.addEventListener("keydown",onKeyDown);
    root.appendChild(backdrop);
    closeButton.focus();
  }

  function renderModules() {
    const container = $("#module-grid");
    if (!container) return;
    const query = ($("#module-search")?.value || "").trim().toLowerCase();
    const visible = modules.filter(module =>
      module.category === state.category &&
      (module.name.toLowerCase().includes(query) || module.description.toLowerCase().includes(query))
    );
    const categoryNames = {Interface:"Интерфейс",Render:"Отображение",World:"Мир",Misc:"Разное"};
    $("#category-title").textContent = categoryNames[state.category] || state.category;
    $("#module-count").textContent = String(visible.length);
    container.innerHTML = "";

    if (!visible.length) {
      const empty = document.createElement("div");
      empty.className = "empty-state";
      empty.textContent = "Ничего не найдено. Попробуй изменить запрос.";
      container.appendChild(empty);
      return;
    }

    visible.forEach(module => {
      const enabled = state.enabled.has(module.id);
      const card = document.createElement("article");
      card.className = "module-card" + (enabled ? " enabled" : "");
      const top = document.createElement("div");
      top.className = "module-card-top";
      const title = document.createElement("h3");
      title.textContent = module.name;
      const status = document.createElement("span");
      status.className = "module-state";
      status.textContent = enabled ? "ВКЛЮЧЕНО" : "ВЫКЛЮЧЕНО";
      top.append(title,status);

      const description = document.createElement("p");
      description.textContent = module.description;
      const actions = document.createElement("div");
      actions.className = "module-actions";
      const toggle = document.createElement("button");
      toggle.className = "module-toggle";
      toggle.type = "button";
      toggle.setAttribute("role","switch");
      toggle.setAttribute("aria-checked",String(enabled));
      toggle.setAttribute("aria-label",(enabled ? "Выключить " : "Включить ")+module.name);
      toggle.addEventListener("click",() => {
        if (state.enabled.has(module.id)) state.enabled.delete(module.id);
        else state.enabled.add(module.id);
        saveState();
        renderModules();
      });
      const configure = document.createElement("button");
      configure.className = "module-settings";
      configure.type = "button";
      configure.textContent = "Настроить";
      configure.addEventListener("click",() => openSettings(module));
      actions.append(toggle,configure);
      card.append(top,description,actions);
      container.appendChild(card);
    });
  }

  function syncHud() {
    const selectors = {
      watermark:".preview-watermark",
      fps:".preview-fps",
      keystrokes:".preview-keystrokes",
      arraylist:".preview-array",
      coordinates:".preview-coordinates"
    };
    Object.keys(selectors).forEach(key => {
      const input = $("[data-hud='"+key+"']");
      const node = $(selectors[key]);
      if (input) input.checked = !!state.hud[key];
      if (node) node.classList.toggle("preview-hidden",!state.hud[key]);
    });
    const slider = $("#hud-scale");
    if (slider) slider.value = String(state.hudScale);
    const output = $("#hud-scale-value");
    if (output) output.textContent = state.hudScale+"%";
    const preview = $("#game-preview");
    if (preview) preview.style.setProperty("--hud-scale",String(state.hudScale/100));
  }

  function captureProfile(name) {
    return {
      id:"profile-"+Date.now()+"-"+Math.floor(Math.random()*10000),
      name,
      subtitle:"Пользовательский профиль оформления",
      accent:state.accent,
      preset:"CUSTOM",
      snapshot:JSON.parse(JSON.stringify({
        enabled:Array.from(state.enabled),
        preferences:state.preferences,
        hud:state.hud,
        hudScale:state.hudScale,
        modules:modules.map(module => ({id:module.id,settings:module.settings}))
      }))
    };
  }

  function applyProfile(profile) {
    if (profile.snapshot) {
      state.enabled = new Set(profile.snapshot.enabled || []);
      Object.assign(state.preferences,profile.snapshot.preferences || {});
      Object.assign(state.hud,profile.snapshot.hud || {});
      if (Number.isFinite(profile.snapshot.hudScale)) state.hudScale = profile.snapshot.hudScale;
      (profile.snapshot.modules || []).forEach(savedModule => {
        const module = modules.find(item => item.id === savedModule.id);
        if (!module || !Array.isArray(savedModule.settings)) return;
        savedModule.settings.forEach(savedSetting => {
          const setting = module.settings.find(item => item.name === savedSetting.name);
          if (setting && setting.type === savedSetting.type) Object.assign(setting,savedSetting);
        });
      });
    }
    applyAccent(profile.accent || "#a98bff");
    applyPreferences();
    syncHud();
    renderModules();
    saveState();
    showToast("Профиль «"+profile.name+"» применён");
  }

  function renderProfiles() {
    const grid = $("#config-grid");
    if (!grid) return;
    grid.innerHTML = "";
    $("#profile-count").textContent = String(state.profiles.length);
    state.profiles.forEach((profile,index) => {
      const card = document.createElement("article");
      card.className = "config-card";
      const preview = document.createElement("div");
      preview.className = "config-preview";
      preview.style.setProperty("--profile-accent",profile.accent || state.accent);
      const logo = document.createElement("span");
      logo.textContent = "K";
      const tag = document.createElement("i");
      tag.textContent = profile.preset || "PRESET";
      preview.append(logo,tag);
      const title = document.createElement("b");
      title.textContent = profile.name;
      const subtitle = document.createElement("small");
      subtitle.textContent = profile.subtitle || "Локальный профиль интерфейса";
      const actions = document.createElement("div");
      actions.className = "config-actions";
      const apply = document.createElement("button");
      apply.className = "primary-action";
      apply.type = "button";
      apply.textContent = "Применить";
      apply.addEventListener("click",() => applyProfile(profile));
      actions.appendChild(apply);
      if (index > 1) {
        const remove = document.createElement("button");
        remove.type = "button";
        remove.textContent = "Удалить";
        remove.addEventListener("click",() => {
          state.profiles = state.profiles.filter(item => item.id !== profile.id);
          persistProfiles();
          renderProfiles();
          showToast("Профиль удалён");
        });
        actions.appendChild(remove);
      }
      card.append(preview,title,subtitle,actions);
      grid.appendChild(card);
    });
  }

  function persistProfiles() {
    try { localStorage.setItem(STORAGE_KEY+"_profiles",JSON.stringify(state.profiles)); } catch (error) {}
  }

  function loadProfiles() {
    try {
      const saved = JSON.parse(localStorage.getItem(STORAGE_KEY+"_profiles") || "null");
      if (Array.isArray(saved) && saved.length) state.profiles = saved;
    } catch (error) {}
  }

  function bindEvents() {
    $$("[data-page]").forEach(button => button.addEventListener("click",event => {
      event.preventDefault();
      showPage(button.dataset.page);
    }));
    $$("[data-go]").forEach(button => button.addEventListener("click",() => showPage(button.dataset.go)));

    $$(".category").forEach(button => button.addEventListener("click",() => {
      state.category = button.dataset.category;
      $$(".category").forEach(item => item.classList.toggle("active",item === button));
      renderModules();
    }));
    $("#module-search")?.addEventListener("input",renderModules);

    $$("[data-hud]").forEach(input => input.addEventListener("change",() => {
      state.hud[input.dataset.hud] = input.checked;
      syncHud();
      saveState();
    }));
    $("#hud-scale")?.addEventListener("input",event => {
      state.hudScale = Number(event.target.value);
      syncHud();
      saveState();
    });
    $("#reset-hud")?.addEventListener("click",() => {
      state.hud = {watermark:true,fps:true,keystrokes:true,arraylist:true,coordinates:true};
      state.hudScale = 100;
      syncHud();
      saveState();
      showToast("HUD восстановлен");
    });

    $$(".theme-choice").forEach(button => button.addEventListener("click",() => {
      applyAccent(button.dataset.color);
      showToast("Цветовая тема изменена");
    }));

    ["animations","glow","compact"].forEach(id => {
      const input = $("#"+id);
      input?.addEventListener("change",() => {
        state.preferences[id] = input.checked;
        applyPreferences();
        saveState();
        showToast("Настройка оформления сохранена");
      });
    });

    $("#new-config")?.addEventListener("click",() => {
      const name = window.prompt("Название профиля:");
      if (!name || !name.trim()) return;
      state.profiles.push(captureProfile(name.trim().slice(0,32)));
      persistProfiles();
      renderProfiles();
      showToast("Профиль добавлен");
    });
  }

  loadState();
  loadProfiles();
  bindEvents();
  applyAccent(state.accent);
  applyPreferences();
  syncHud();
  renderModules();
  renderProfiles();
  showPage("home");
})();