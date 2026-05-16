// Script global de l'interface.
// Il ajoute de petites interactions UX sans changer les données côté serveur.
(function () {
  // Petite fonction utilitaire : elle attend que le DOM soit prêt avant d'exécuter le code.
  const ready = (fn) => document.readyState !== 'loading' ? fn() : document.addEventListener('DOMContentLoaded', fn);
  // Tout ce qui est ici se lance quand la page est chargée.
  ready(() => {
    // Ajoute une confirmation sur les boutons qui possèdent l'attribut data-confirm.
    document.querySelectorAll('[data-confirm]').forEach((el) => {
      el.addEventListener('click', (event) => {
        // Message personnalisé, sinon message par défaut.
        const message = el.getAttribute('data-confirm') || 'Confirmer cette action ?';
        // Si l'utilisateur annule, on bloque l'envoi du formulaire ou l'action du bouton.
        if (!window.confirm(message)) event.preventDefault();
      });
    });

    // Affiche le nom du fichier choisi dans les zones d'upload.
    document.querySelectorAll('input[type="file"]').forEach((input) => {
      input.addEventListener('change', () => {
        // On cherche le texte .file-name le plus proche du champ fichier.
        const label = input.closest('.upload-zone')?.querySelector('.file-name');
        // Si un fichier existe, on affiche son nom, sinon on remet le texte par défaut.
        if (label) label.textContent = input.files.length ? input.files[0].name : 'Aucun fichier sélectionné';
      });
    });

    // Active les champs de recherche qui filtrent une table ou une grille.
    document.querySelectorAll('[data-filter-target]').forEach((search) => {
      // L'attribut data-filter-target contient le sélecteur du bloc à filtrer.
      const target = document.querySelector(search.getAttribute('data-filter-target'));
      // Si la cible n'existe pas sur cette page, on ignore ce champ.
      if (!target) return;
      // Les éléments filtrables portent l'attribut data-filter-item.
      const items = target.querySelectorAll('[data-filter-item]');
      search.addEventListener('input', () => {
        // On compare en minuscules pour rendre la recherche plus souple.
        const value = search.value.trim().toLowerCase();
        items.forEach((item) => {
          // L'élément est masqué si son texte ne contient pas la recherche.
          item.hidden = value && !item.textContent.toLowerCase().includes(value);
        });
      });
    });

    // Remplit les barres de progression à partir de l'attribut data-progress.
    document.querySelectorAll('[data-progress]').forEach((bar) => {
      // La valeur est limitée entre 0 et 100 pour éviter un dépassement visuel.
      const value = Math.max(0, Math.min(100, Number(bar.getAttribute('data-progress')) || 0));
      // La largeur CSS représente le pourcentage de progression.
      bar.style.width = value + '%';
    });
  });
})();
