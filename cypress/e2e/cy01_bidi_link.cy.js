// CY-01: Selenium documentation homepage -> WebDriver -> BiDi, verify heading and URL.
describe("CY-01 - WebDriver BiDi navigation", () => {
  it("navigates from the homepage to the WebDriver BiDi page", () => {
    cy.visit("/documentation/");

    // Expand the "WebDriver" sidebar section, then click its "BiDi" child link.
    cy.get("#m-documentationwebdriver").click();
    cy.get("#m-documentationwebdriverbidi").should("be.visible").click();

    cy.get("h1").should("have.text", "WebDriver BiDi");
    cy.url().should("include", "/documentation/webdriver/bidi/");
  });
});
