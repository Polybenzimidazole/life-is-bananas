const { createApp } = Vue;

createApp({
    data() {
        return {
            crudApiUrl: 'http://localhost:8080/recipes',
            apiUrl: 'http://localhost:8085/recipes',
            recipes: [],
            newRecipe: { name: '', description: '' },
            searchId: '',
            searchResult: '',
            addFeedback: ''
        };
    },
    methods: {
        async fetchAllRecipes() {
            const res = await fetch(`${this.apiUrl}/all`);
            this.recipes = await res.json();
            this.recipes = data.map(recipe => ({
                ...recipe,
                loading: false,
                aiReview: null
            }));
        },
        async addRecipe() {
            const res = await fetch(`${this.apiUrl}/add`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(this.newRecipe)
            });
            if (res.ok) {
                const created = await res.json();
                this.addFeedback = `Recept toegevoegd: ${created.name}`;
                this.newRecipe = { name: '', description: '' };
                this.fetchAllRecipes();
            }
        },
        async searchRecipe() {
            try {
                const res = await fetch(`${this.apiUrl}/${this.searchId}`);
                if (!res.ok) throw new Error("Niet gevonden");
                const recipe = await res.json();
                this.searchResult = `Gevonden: ${recipe.name} - ${recipe.description}`;
            } catch (err) {
                this.searchResult = "Recept niet gevonden!";
            }
        },

        async analyzeRecipe(recipe) {
            recipe.loading = true;
            try {
                const res = await fetch(`${this.aiApiUrl}/analyze`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        recipeName: recipe.name,
                        recipeDescription: recipe.description
                    })
                });

                if (res.ok) {
                    const reviewData = await res.json();
                    recipe.aiReview = reviewData;
                } else {
                    alert("Error while analyzing recipe");
                }
            } catch (err) {
                console.error("Error network microservice IA :", err);
                alert("Unable to conatct the microservice on the port 8085");
            } finally {
                recipe.loading = false;
            }
        },
        async deleteAll() {
            // Eventuele optie om via delete-endpoints de data op te schonen
            this.recipes = [];
        }
    }
}).mount('#app');