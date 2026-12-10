/* CircuitCore wiki — tiny dependency-free interactions. */
(() => {
  "use strict";

  const $ = (selector, root = document) => root.querySelector(selector);
  const $$ = (selector, root = document) => Array.from(root.querySelectorAll(selector));

  // ---------------------------------------------------------------------
  // Mobile navigation
  // ---------------------------------------------------------------------
  const navToggle = $(".nav-toggle");
  const siteNav = $("#site-nav");

  if (navToggle && siteNav) {
    const setNav = (open) => {
      navToggle.setAttribute("aria-expanded", String(open));
      siteNav.classList.toggle("is-open", open);
    };

    navToggle.addEventListener("click", () => {
      setNav(navToggle.getAttribute("aria-expanded") !== "true");
    });

    siteNav.addEventListener("click", (event) => {
      if (event.target.closest("a")) setNav(false);
    });

    document.addEventListener("keydown", (event) => {
      if (event.key === "Escape") setNav(false);
    });

    document.addEventListener("click", (event) => {
      if (!event.target.closest(".site-header")) setNav(false);
    });

    window.addEventListener("resize", () => {
      if (window.innerWidth > 1120) setNav(false);
    });
  }

  // ---------------------------------------------------------------------
  // Copy buttons + toast
  // ---------------------------------------------------------------------
  let toastTimer = null;

  const ensureToast = () => {
    let toast = $(".toast");
    if (!toast) {
      toast = document.createElement("div");
      toast.className = "toast";
      toast.setAttribute("role", "status");
      toast.setAttribute("aria-live", "polite");
      document.body.appendChild(toast);
    }
    return toast;
  };

  const showToast = (message) => {
    const toast = ensureToast();
    toast.textContent = message;
    toast.classList.add("is-visible");
    window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(() => toast.classList.remove("is-visible"), 1800);
  };

  const copyText = async (text) => {
    if (navigator.clipboard && window.isSecureContext) {
      try {
        await navigator.clipboard.writeText(text);
        return true;
      } catch (_) {
        // Permission denied or unsupported: fall back to execCommand below.
      }
    }
    const area = document.createElement("textarea");
    area.value = text;
    area.setAttribute("readonly", "");
    area.style.position = "fixed";
    area.style.opacity = "0";
    document.body.appendChild(area);
    area.select();
    let ok = false;
    try {
      ok = document.execCommand("copy");
    } catch (_) {
      ok = false;
    }
    document.body.removeChild(area);
    return ok;
  };

  document.addEventListener("click", async (event) => {
    const button = event.target.closest("[data-copy]");
    if (!button) return;
    const text = button.getAttribute("data-copy") || "";
    if (!text) return;
    let ok = false;
    try {
      ok = await copyText(text);
    } catch (_) {
      ok = false;
    }
    if (ok) {
      const original = button.textContent;
      button.classList.add("is-copied");
      button.textContent = "Copied";
      showToast("Copied to clipboard");
      window.setTimeout(() => {
        button.classList.remove("is-copied");
        button.textContent = original;
      }, 1400);
    } else {
      showToast("Copy failed — select the text manually");
    }
  });

  // ---------------------------------------------------------------------
  // Generic filtering helpers
  // ---------------------------------------------------------------------
  const normalise = (value) => (value || "").toLowerCase().trim();

  const wireFilter = ({ cards, search, selects, count, empty, reset, totalLabel, kindButtons, onApply }) => {
    if (!cards.length) return;

    const apply = () => {
      const term = normalise(search ? search.value : "");
      let shown = 0;

      cards.forEach((card) => {
        const haystack = card.getAttribute("data-search") || "";
        let visible = !term || haystack.includes(term);

        selects.forEach(({ element, attribute }) => {
          if (!element || !attribute) return;
          const value = element.value;
          if (value && value !== "all" && card.getAttribute(attribute) !== value) {
            visible = false;
          }
        });

        card.hidden = !visible;
        if (visible) shown += 1;
      });

      if (count) {
        count.textContent =
          totalLabel === "machines"
            ? `Showing ${shown} of ${cards.length} machines`
            : totalLabel === "recipes"
              ? `Showing ${shown} of ${cards.length} recipes`
              : `Showing ${shown} of ${cards.length} items`;
      }
      if (empty) empty.hidden = shown !== 0;
      if (onApply) onApply(shown);
    };

    if (search) {
      search.addEventListener("input", apply);
      search.addEventListener("search", apply);
    }
    selects.forEach(({ element }) => {
      if (element) element.addEventListener("change", apply);
    });
    if (reset) {
      reset.addEventListener("click", () => {
        if (search) search.value = "";
        selects.forEach(({ element }) => {
          if (element) element.value = "all";
        });
        if (kindButtons) {
          kindButtons.forEach((button) => {
            const active = button.getAttribute("data-kind") === "all";
            button.classList.toggle("is-active", active);
            button.setAttribute("aria-pressed", String(active));
          });
        }
        apply();
      });
    }

    apply();
    return apply;
  };

  // ---------------------------------------------------------------------
  // Machines page
  // ---------------------------------------------------------------------
  const machineGrid = $("#machine-grid");
  if (machineGrid) {
    const machineCards = $$(".machine-card", machineGrid);
    const machineSearch = $("#machine-search");
    const machineCount = $("#machine-count");
    const machineEmpty = $("#machine-empty");
    const kindButtons = $$(".filter-chip[data-kind]");
    let activeKind = "all";

    const applyKind = () => {
      let shown = 0;
      machineCards.forEach((card) => {
        const term = normalise(machineSearch ? machineSearch.value : "");
        const haystack = card.getAttribute("data-search") || "";
        const matchesTerm = !term || haystack.includes(term);
        const matchesKind = activeKind === "all" || card.getAttribute("data-kind") === activeKind;
        const visible = matchesTerm && matchesKind;
        card.hidden = !visible;
        if (visible) shown += 1;
      });
      if (machineCount) machineCount.textContent = `Showing ${shown} of ${machineCards.length} machines`;
      if (machineEmpty) machineEmpty.hidden = shown !== 0;
    };

    kindButtons.forEach((button) => {
      button.addEventListener("click", () => {
        activeKind = button.getAttribute("data-kind") || "all";
        kindButtons.forEach((other) => {
          const active = other === button;
          other.classList.toggle("is-active", active);
          other.setAttribute("aria-pressed", String(active));
        });
        applyKind();
      });
    });

    if (machineSearch) {
      machineSearch.addEventListener("input", applyKind);
      machineSearch.addEventListener("search", applyKind);
    }
    applyKind();
  }

  // ---------------------------------------------------------------------
  // Items page
  // ---------------------------------------------------------------------
  const itemGrid = $("#item-grid");
  if (itemGrid) {
    const itemCards = $$(".item-card", itemGrid);
    const search = $("#item-search");
    const category = $("#item-category");
    const tier = $("#item-tier");
    const count = $("#item-count");
    const empty = $("#item-empty");
    const reset = $("#item-reset");

    const apply = () => {
      const term = normalise(search ? search.value : "");
      const cat = category ? category.value : "all";
      const tierValue = tier ? tier.value : "all";
      let shown = 0;

      itemCards.forEach((card) => {
        const haystack = card.getAttribute("data-search") || "";
        const visible =
          (!term || haystack.includes(term)) &&
          (cat === "all" || card.getAttribute("data-category") === cat) &&
          (tierValue === "all" || card.getAttribute("data-tier") === tierValue);
        card.hidden = !visible;
        if (visible) shown += 1;
      });

      if (count) count.textContent = `Showing ${shown} of ${itemCards.length} items`;
      if (empty) empty.hidden = shown !== 0;
    };

    const params = new URLSearchParams(window.location.search);
    const tierParam = params.get("tier");
    if (tierParam && tier) tier.value = tierParam;

    if (search) {
      search.addEventListener("input", apply);
      search.addEventListener("search", apply);
    }
    if (category) category.addEventListener("change", apply);
    if (tier) tier.addEventListener("change", apply);
    if (reset) {
      reset.addEventListener("click", () => {
        if (search) search.value = "";
        if (category) category.value = "all";
        if (tier) tier.value = "all";
        apply();
      });
    }
    apply();
  }

  // ---------------------------------------------------------------------
  // Recipes page
  // ---------------------------------------------------------------------
  const recipeGrid = $("#recipe-grid");
  if (recipeGrid) {
    const recipeCards = $$(".recipe-card", recipeGrid);
    const search = $("#recipe-search");
    const machine = $("#recipe-machine");
    const count = $("#recipe-count");
    const empty = $("#recipe-empty");
    const reset = $("#recipe-reset");

    const apply = () => {
      const term = normalise(search ? search.value : "");
      const machineValue = machine ? machine.value : "all";
      let shown = 0;

      recipeCards.forEach((card) => {
        const haystack = card.getAttribute("data-search") || "";
        const visible =
          (!term || haystack.includes(term)) &&
          (machineValue === "all" || card.getAttribute("data-machine") === machineValue);
        card.hidden = !visible;
        if (visible) shown += 1;
      });

      if (count) count.textContent = `Showing ${shown} of ${recipeCards.length} recipes`;
      if (empty) empty.hidden = shown !== 0;
    };

    const params = new URLSearchParams(window.location.search);
    const machineParam = params.get("machine");
    if (machineParam && machine) {
      machine.value = machineParam;
      if (machine.value !== machineParam) {
        machine.value = "all";
      }
    }

    if (search) {
      search.addEventListener("input", apply);
      search.addEventListener("search", apply);
    }
    if (machine) machine.addEventListener("change", apply);
    if (reset) {
      reset.addEventListener("click", () => {
        if (search) search.value = "";
        if (machine) machine.value = "all";
        apply();
        const url = new URL(window.location.href);
        url.searchParams.delete("machine");
        window.history.replaceState({}, "", url);
      });
    }
    apply();
  }
})();
