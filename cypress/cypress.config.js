const { defineConfig } = require("cypress");

module.exports = defineConfig({
  e2e: {
    baseUrl: "https://www.selenium.dev",
    specPattern: "e2e/**/*.cy.js",
    supportFile: "support/e2e.js",
    fixturesFolder: false,
    defaultCommandTimeout: 15000,
    video: false,
    setupNodeEvents(on, config) {
      return config;
    },
  },
});
