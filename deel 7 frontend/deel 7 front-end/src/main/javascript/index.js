const path = require('path');
const express = require('express');

// Overschrijfbaar met omgevingsvariabelen, bv. PORT=5050 of
// RECIPES_API_URL=http://localhost:9085
const PORT = Number(process.env.PORT) || 5000;
const RECIPES_API_URL = (process.env.RECIPES_API_URL || 'http://localhost:8085').replace(/\/+$/, '');

const app = express();

// De pagina zelf: index.html en script.js.
app.use(express.static(path.join(__dirname, '..', 'public')));

// Vue komt uit node_modules en niet van een CDN. Zo werkt de pagina ook
// zonder internet, en testen de end-to-end-testen altijd dezelfde Vue-versie.
const VUE_BESTAND = path.join(path.dirname(require.resolve('vue/package.json')), 'dist', 'vue.global.prod.js');
app.get('/vendor/vue.js', (req, res) => res.sendFile(VUE_BESTAND));

// Alles onder /api gaat door naar de receptenmicroservice. De browser praat
// zo enkel met deze server: er zijn geen CORS-instellingen nodig en het adres
// van de microservice staat op één plaats.
app.use('/api', express.raw({ type: '*/*', limit: '1mb' }), async (req, res) => {
    const doel = RECIPES_API_URL + req.url;
    // Zonder body zet express.raw een leeg object klaar: dat sturen we niet door.
    const heeftBody = Buffer.isBuffer(req.body) && req.body.length > 0;
    try {
        const antwoord = await fetch(doel, {
            method: req.method,
            headers: heeftBody ? { 'Content-Type': req.get('Content-Type') } : {},
            body: heeftBody ? req.body : undefined
        });
        res.status(antwoord.status);
        const type = antwoord.headers.get('Content-Type');
        if (type) res.set('Content-Type', type);
        res.send(Buffer.from(await antwoord.arrayBuffer()));
    } catch (fout) {
        console.error(`Receptenservice niet bereikbaar op ${doel}: ${fout.message}`);
        res.status(502).json({ fout: `De receptenservice op ${RECIPES_API_URL} is niet bereikbaar.` });
    }
});

app.listen(PORT, () => {
    console.log(`Frontend draait op http://localhost:${PORT}`);
    console.log(`API-verzoeken gaan naar ${RECIPES_API_URL}`);
});
