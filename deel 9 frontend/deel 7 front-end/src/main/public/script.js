const { createApp } = Vue;

// Alle verzoeken gaan via de Express-server (javascript/index.js), die ze
// doorstuurt naar de receptenmicroservice op poort 8085.
const API = '/api';

const JSON_HEADERS = { 'Content-Type': 'application/json' };

createApp({
    data() {
        return {
            recipes: [],
            geladen: false,
            lijstMelding: '',
            lijstFout: '',
            newRecipe: { name: '', description: '' },
            addFeedback: '',
            addFout: false,
            searchId: '',
            searchResult: '',
            bewerkId: null,
            bewerkRecept: { name: '', description: '' },
            bewerkFout: '',
            // Aantal afgeronde acties. De end-to-end-testen wachten tot dit getal
            // stijgt, in plaats van een vaste tijd te slapen.
            afgehandeld: 0
        };
    },
    mounted() {
        this.fetchAllRecipes();
    },
    methods: {
        // Voert een actie uit en telt ze daarna als afgehandeld, ook bij een fout.
        async actie(werk) {
            try {
                await werk();
            } finally {
                this.afgehandeld++;
            }
        },

        wisMeldingen() {
            this.lijstMelding = '';
            this.lijstFout = '';
        },

        // Haalt de lijst opnieuw op. Bij een fout blijft er een lege lijst over.
        async herlaad() {
            try {
                const res = await fetch(`${API}/recipes/all`);
                if (!res.ok) throw new Error(`HTTP ${res.status}`);
                const data = await res.json();
                this.recipes = data.map(recipe => ({
                    ...recipe,
                    loading: false,
                    aiReview: null,
                    aiFout: ''
                }));
            } catch (err) {
                this.recipes = [];
                this.lijstMelding = '';
                this.lijstFout = 'Kan de recepten niet ophalen. Draait de receptenservice?';
            } finally {
                this.geladen = true;
            }
        },

        fetchAllRecipes() {
            return this.actie(async () => {
                this.wisMeldingen();
                await this.herlaad();
            });
        },

        addRecipe() {
            return this.actie(async () => {
                const name = this.newRecipe.name.trim();
                const description = this.newRecipe.description.trim();
                if (!name) {
                    this.toonToevoegResultaat('Vul een naam in.', true);
                    return;
                }
                try {
                    const res = await fetch(`${API}/recipes/add`, {
                        method: 'POST',
                        headers: JSON_HEADERS,
                        body: JSON.stringify({ name, description })
                    });
                    if (!res.ok) throw new Error(`HTTP ${res.status}`);
                    const created = await res.json();
                    this.toonToevoegResultaat(`Recept toegevoegd: ${created.name}`, false);
                    this.newRecipe = { name: '', description: '' };
                } catch (err) {
                    this.toonToevoegResultaat('Het recept kon niet toegevoegd worden.', true);
                    return;
                }
                this.wisMeldingen();
                await this.herlaad();
            });
        },

        toonToevoegResultaat(tekst, isFout) {
            this.addFeedback = tekst;
            this.addFout = isFout;
        },

        searchRecipe() {
            return this.actie(async () => {
                const id = String(this.searchId).trim();
                if (!/^\d+$/.test(id)) {
                    this.searchResult = 'Voer een geldig ID in.';
                    return;
                }
                try {
                    const res = await fetch(`${API}/recipes/${id}`);
                    if (res.status >= 500) throw new Error(`HTTP ${res.status}`);
                    // Een onbekend id geeft 200 met een lege body terug.
                    const tekst = res.ok ? await res.text() : '';
                    if (!tekst) {
                        this.searchResult = 'Recept niet gevonden!';
                        return;
                    }
                    const recipe = JSON.parse(tekst);
                    this.searchResult = `Gevonden: ${recipe.name} - ${recipe.description}`;
                } catch (err) {
                    this.searchResult = 'Zoeken is mislukt. Draait de receptenservice?';
                }
            });
        },

        startBewerken(recipe) {
            this.bewerkId = recipe.id;
            this.bewerkRecept = { name: recipe.name, description: recipe.description };
            this.bewerkFout = '';
        },

        stopBewerken() {
            this.bewerkId = null;
            this.bewerkFout = '';
        },

        saveRecipe(recipe) {
            return this.actie(async () => {
                const name = this.bewerkRecept.name.trim();
                const description = this.bewerkRecept.description.trim();
                if (!name) {
                    this.bewerkFout = 'Vul een naam in.';
                    return;
                }
                try {
                    const res = await fetch(`${API}/recipes/update/${recipe.id}`, {
                        method: 'PUT',
                        headers: JSON_HEADERS,
                        body: JSON.stringify({ name, description })
                    });
                    if (!res.ok) throw new Error(`HTTP ${res.status}`);
                } catch (err) {
                    this.bewerkFout = 'Het recept kon niet gewijzigd worden.';
                    return;
                }
                this.stopBewerken();
                this.wisMeldingen();
                this.lijstMelding = `Recept gewijzigd: ${name}`;
                await this.herlaad();
            });
        },

        deleteRecipe(recipe) {
            return this.actie(async () => {
                this.wisMeldingen();
                try {
                    const res = await fetch(`${API}/recipes/delete/${recipe.id}`, { method: 'DELETE' });
                    if (!res.ok) throw new Error(`HTTP ${res.status}`);
                } catch (err) {
                    this.lijstFout = `Het recept ${recipe.name} kon niet verwijderd worden.`;
                    return;
                }
                this.lijstMelding = `Recept verwijderd: ${recipe.name}`;
                await this.herlaad();
            });
        },

        // Verwijdert alle recepten in de receptenservice, na bevestiging.
        deleteAll() {
            return this.actie(async () => {
                if (!window.confirm('Wil je echt alle recepten verwijderen?')) return;
                this.wisMeldingen();
                try {
                    const res = await fetch(`${API}/recipes/all`);
                    if (!res.ok) throw new Error(`HTTP ${res.status}`);
                    for (const recipe of await res.json()) {
                        const verwijderd = await fetch(`${API}/recipes/delete/${recipe.id}`, { method: 'DELETE' });
                        if (!verwijderd.ok) throw new Error(`HTTP ${verwijderd.status}`);
                    }
                    this.lijstMelding = 'Alle recepten zijn verwijderd.';
                } catch (err) {
                    this.lijstFout = 'Niet alle recepten konden verwijderd worden.';
                }
                await this.herlaad();
            });
        },

        analyzeRecipe(recipe) {
            return this.actie(async () => {
                recipe.loading = true;
                recipe.aiFout = '';
                try {
                    const res = await fetch(`${API}/ai/recipes/analyze`, {
                        method: 'POST',
                        headers: JSON_HEADERS,
                        body: JSON.stringify({
                            recipeName: recipe.name,
                            recipeDescription: recipe.description
                        })
                    });
                    if (!res.ok) throw new Error(`HTTP ${res.status}`);
                    recipe.aiReview = await res.json();
                } catch (err) {
                    console.error('Fout bij de AI-beoordeling:', err);
                    recipe.aiFout = 'De AI-beoordeling is mislukt. Is de OpenAI-sleutel ingesteld?';
                } finally {
                    recipe.loading = false;
                }
            });
        }
    }
}).mount('#app');
