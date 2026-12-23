// Les pages fonctionnent sans ce fichier : il ajoute seulement du confort.

// 1. Demander confirmation avant une suppression
const fenetre = document.getElementById('confirmation');
document.querySelectorAll('form[data-confirmer]').forEach((formulaire) => {
    formulaire.addEventListener('submit', (evenement) => {
        evenement.preventDefault();
        fenetre.querySelector('p').textContent = formulaire.dataset.confirmer;
        fenetre.querySelector('.danger').textContent = formulaire.dataset.action;
        fenetre.returnValue = 'non';
        fenetre.addEventListener('close', () => {
            if (fenetre.returnValue === 'oui') {
                formulaire.submit();
            }
        }, { once: true });
        fenetre.showModal();
    });
});

// 2. Montrer le bouton « Affecter » seulement quand l'encadrant choisi change
document.querySelectorAll('form[data-si-change]').forEach((formulaire) => {
    const choix = formulaire.querySelector('select');
    const bouton = formulaire.querySelector('button');
    const depart = choix.value;
    const actualiser = () => {
        bouton.style.visibility = choix.value === depart ? 'hidden' : 'visible';
    };
    choix.addEventListener('change', actualiser);
    actualiser();
});

// 3. Remplir les anneaux des étapes pendant que l'étudiant bouge les curseurs
const curseurs = [...document.querySelectorAll('.curseurs input[type=range]')];
if (curseurs.length > 0) {
    const anneaux = [...document.querySelectorAll('.anneaux li')];
    const total = document.querySelector('.progression .total');

    curseurs.forEach((curseur, rang) => {
        curseur.addEventListener('input', () => {
            curseur.style.setProperty('--fait', `${curseur.value}%`);
            curseur.form.querySelector('output').textContent = `${curseur.value} %`;
            anneaux[rang].style.setProperty('--fait', `${curseur.value}%`);
            anneaux[rang].querySelector('.part').textContent = `${curseur.value} %`;

            const somme = curseurs.reduce((cumul, autre) => cumul + Number(autre.value), 0);
            total.textContent = `${Math.round(somme / curseurs.length)} %`;
        });
    });
}
