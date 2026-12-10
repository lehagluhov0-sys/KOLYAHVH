(() => {
  "use strict";

  const modules = [
    { name:"Aim Assist", category:"Combat", description:"Параметры наведения", settings:[
      {type:"range",name:"Range",min:1,max:6,step:.1,value:3.5},
      {type:"range",name:"FOV",min:10,max:180,step:1,value:90},
      {type:"checkbox",name:"Players only",value:true}
    ]},
    { name:"Trigger Assist", category:"Combat", description:"Параметры вспомогательного клика", settings:[
      {type:"range",name:"CPS",min:1,max:20,step:1,value:8},
      {type:"checkbox",name:"Players only",value:true}
    ]},
    { name:"Velocity", category:"Combat", description:"Настройки отбрасывания", settings:[
      {type:"range",name:"Horizontal",min:0,max:100,step:1,value:80},
      {type:"range",name:"Vertical",min:0,max:100,step:1,value:80}
    ]},
    { name:"Sprint", category:"Movement", description:"Параметры бега", settings:[
      {type:"checkbox",name:"Keep sprint",value:true},
      {type:"select",name:"Mode",value:"Legit",options:["Legit","Omni"]}
    ]},
    { name:"Safe Walk", category:"Movement", description:"Поведение у края блоков", settings:[
      {type:"checkbox",name:"Sneak at edge",value:true}
    ]},
    { name:"Step", category:"Movement", description:"Настройка высоты шага", settings:[
      {type:"range",name:"Height",min:.5,max:2.5,step:.1,value:1}
    ]},
    { name:"Auto Tool", category:"Player", description:"Выбор инструмента", settings:[
      {type:"checkbox",name:"Only best tool",value:true},
      {type:"select",name:"Switch",value:"Silent",options:["Silent","Visible"]}
    ]},
    { name:"Full Bright", category:"Render", description:"Параметры яркости", settings:[
      {type:"range",name:"Brightness",min:1,max:16,step:.5,value:12}
    ]},
    { name:"Player ESP", category:"Render", description:"Визуальные параметры игроков", settings:[
      {type:"range",name:"Distance",min:8,max:128,step:1,value:64},
      {type:"checkbox",name:"Show names",value:true},
      {type:"checkbox",name:"Show invisible",value:false}
    ]},
    { name:"HUD", category:"Render", description:"Экранные элементы клиента", settings:[
      {type:"checkbox",name:"Watermark",value:true},
      {type:"checkbox",name:"Array list",value:true},
      {type:"checkbox",name:"Coordinates",value:false}
    ]},
    { name:"Time Changer", category:"World", description:"Вариант отображения времени", settings:[
      {type:"select",name:"Time",value:"Day",options:["Day","Sunset","Night"]}
    ]},
    { name:"Notifications", category:"Misc", description:"Уведомления интерфейса", settings:[
      {type:"checkbox",name:"Module notifications",value:true},
      {type:"checkbox",name:"Sound",value:false}
    ]}
  ];

  const state = {
    category:"Combat",
    enabled:new Set(),
    selectedModule:null
  };

  const $ = (selector, root=document) => root.querySelector(selector);
  const $$ = (selector, root=document) => Array.from(root.querySelectorAll(selector));

  function toast(message) {
    const node = $("#toast");
    if (!node) return;
    node.textContent = message;
    node.classList.add("show");
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => node.classList.remove("show"), 2100);
  }

  function showPage(page) {
    $$(".page").forEach(node => node.classList.toggle("active", node.id === "page-" + page));
    $$(".nav-item").forEach(node => node.classList.toggle("active", node.dataset.page === page));
    const nav = $("[data-page='" + page + "']");
    const label = nav ? nav.textContent.trim().replace(/^\S+\s*/, "") : page;
    $("#crumb-name").textContent = page === "home" ? "OVERVIEW" : label.toUpperCase();
  }

  function openSettings(module) {
    state.selectedModule = module;
    const backdrop = document.createElement("div");
    backdrop.className = "dialog-backdrop";
    backdrop.innerHTML = '<div class="dialog" role="dialog" aria-modal="true"><div class="dialog-head"><div><h3></h3><div class="muted">MODULE SETTINGS / PREVIEW</div></div><button class="dialog-close" aria-label="Закрыть">×</button></div><div class="dialog-content"></div></div>';
    $(".dialog-head h3", backdrop).textContent = module.name;
    const content = $(".dialog-content", backdrop);

    module.settings.forEach((setting, index) => {
      const row = document.createElement("div");
      row.className = "dialog-setting";
      const label = document.createElement("label");
      label.textContent = setting.name;

      if (setting.type === "range") {
        const output = document.createElement("output");
        output.textContent = setting.value;
        label.appendChild(output);
        const input = document.createElement("input");
        input.type = "range";
        input.min = setting.min;
        input.max = setting.max;
        input.step = setting.step;
        input.value = setting.value;
        input.addEventListener("input", () => {
          setting.value = Number(input.value);
          output.textContent = setting.value;
        });
        row.append(label,input);
      } else if (setting.type === "checkbox") {
        const input = document.createElement("input");
        input.type = "checkbox";
        input.checked = setting.value;
        input.addEventListener("change", () => setting.value = input.checked);
        label.appendChild(input);
        row.appendChild(label);
      } else if (setting.type === "select") {
        const select = document.createElement("select");
        setting.options.forEach(option => {
          const item = document.createElement("option");
          item.value = option;
          item.textContent = option;
          select.appendChild(item);
        });
        select.value = setting.value;
        select.addEventListener("change", () => setting.value = select.value);
        label.appendChild(select);
        row.appendChild(label);
      }
      content.appendChild(row);
    });

    const footer = document.createElement("div");
    footer.style.cssText = "display:flex;justify-content:flex-end;gap:8px;margin-top:16px";
    footer.innerHTML = '<button class="btn ghost dialog-cancel">Закрыть</button><button class="btn primary dialog-save">Готово</button>';
    content.appendChild(footer);

    const close = () => backdrop.remove();
    $(".dialog-close", backdrop).addEventListener("click", close);
    $(".dialog-cancel", backdrop).addEventListener("click", close);
    $(".dialog-save", backdrop).addEventListener("click", () => {
      close();
      toast("Настройки предпросмотра обновлены");
    });
    backdrop.addEventListener("click", event => {
      if (event.target === backdrop) close();
    });
    document.body.appendChild(backdrop);
  }

  function renderModules() {
    const container = $("#module-grid");
    if (!container) return;
    const query = ($("#module-search").value || "").trim().toLowerCase();
    const filtered = modules.filter(module =>
      module.category === state.category &&
      (module.name.toLowerCase().includes(query) || module.description.toLowerCase().includes(query))
    );
    $("#category-title").textContent = state.category;
    $("#module-count").textContent = filtered.length;
    container.innerHTML = "";

    if (!filtered.length) {
      container.innerHTML = '<div class="empty-state">Модули не найдены</div>';
      return;
    }

    filtered.forEach(module => {
      const enabled = state.enabled.has(module.name);
      const card = document.createElement("article");
      card.className = "module-card" + (enabled ? " enabled" : "");
      const top = document.createElement("div");
      top.className = "module-card-top";
      const title = document.createElement("h3");
      title.textContent = module.name;
      const stateLabel = document.createElement("span");
      stateLabel.className = "module-state";
      stateLabel.textContent = enabled ? "ENABLED" : "DISABLED";
      top.append(title,stateLabel);

      const description = document.createElement("p");
      description.textContent = module.description;
      const actions = document.createElement("div");
      actions.className = "module-actions";
      const toggle = document.createElement("button");
      toggle.className = "module-toggle";
      toggle.type = "button";
      toggle.setAttribute("aria-label", enabled ? "Выключить " + module.name : "Включить " + module.name);
      toggle.addEventListener("click", () => {
        if (state.enabled.has(module.name)) state.enabled.delete(module.name);
        else state.enabled.add(module.name);
        renderModules();
      });
      const configure = document.createElement("button");
      configure.className = "module-settings";
      configure.type = "button";
      configure.textContent = "Настроить";
      configure.addEventListener("click", () => openSettings(module));
      actions.append(toggle,configure);
      card.append(top,description,actions);
      container.appendChild(card);
    });
  }

  $$("[data-page]").forEach(button => button.addEventListener("click", event => {
    event.preventDefault();
    showPage(button.dataset.page);
  }));
  $$("[data-go]").forEach(button => button.addEventListener("click", () => showPage(button.dataset.go)));

  $$(".category").forEach(button => button.addEventListener("click", () => {
    state.category = button.dataset.category;
    $$(".category").forEach(item => item.classList.toggle("active", item === button));
    renderModules();
  }));

  $("#module-search").addEventListener("input", renderModules);

  $$("[data-hud]").forEach(input => input.addEventListener("change", () => {
    const target = input.dataset.hud;
    const selectors = {
      watermark:".watermark",
      fps:".game-top span:last-child",
      keystrokes:".keystrokes",
      arraylist:".arraylist",
      coordinates:".game-bottom"
    };
    const node = $(selectors[target]);
    if (node) node.style.display = input.checked ? "" : "none";
  }));

  $("#reset-hud").addEventListener("click", () => {
    $$("[data-hud]").forEach(input => {
      input.checked = true;
      input.dispatchEvent(new Event("change"));
    });
    toast("Элементы HUD восстановлены");
  });

  $$("[data-color]").forEach(button => button.addEventListener("click", () => {
    document.documentElement.style.setProperty("--accent", button.dataset.color);
    $$(".swatch").forEach(swatch => swatch.classList.toggle("selected", swatch === button));
    toast("Цвет акцента изменён");
  }));

  ["animations","glow","compact"].forEach(id => {
    const input = $("#" + id);
    input.addEventListener("change", () => {
      if (id === "animations") document.documentElement.style.setProperty("--transition-speed", input.checked ? ".18s" : "0s");
      if (id === "glow") document.body.classList.toggle("no-glow", !input.checked);
      if (id === "compact") document.body.classList.toggle("compact", input.checked);
    });
  });

  $("#new-config").addEventListener("click", () => {
    const name = window.prompt("Название профиля:");
    if (!name || !name.trim()) return;
    const card = document.createElement("article");
    card.className = "config-card";
    const preview = document.createElement("div");
    preview.className = "config-preview";
    preview.innerHTML = "<span>K</span><i>LOCAL PRESET</i>";
    const title = document.createElement("b");
    title.textContent = name.trim();
    const subtitle = document.createElement("small");
    subtitle.textContent = "Локальный профиль предпросмотра";
    const apply = document.createElement("button");
    apply.className = "btn small ghost";
    apply.textContent = "Выбран";
    card.append(preview,title,subtitle,apply);
    $("#config-grid").appendChild(card);
    toast("Профиль добавлен в предпросмотр");
  });

  $$(".apply-config").forEach(button => button.addEventListener("click", () => {
    $$(".apply-config").forEach(item => item.textContent = "Применить");
    button.textContent = "Выбран";
    toast("Профиль предпросмотра выбран");
  }));

  renderModules();
  showPage("home");
})();
