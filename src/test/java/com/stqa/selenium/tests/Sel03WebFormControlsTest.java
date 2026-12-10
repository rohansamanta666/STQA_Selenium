package com.stqa.selenium.tests;

import com.stqa.selenium.pages.WebFormPage;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * SEL-03: select a dropdown option and check the initially unchecked checkbox.
 */
@Listeners(ExtentTestListener.class)
public class Sel03WebFormControlsTest extends BaseTest {

    @Test(description = "Select a dropdown option and check the initially unchecked checkbox on the web form")
    public void dropdownAndCheckboxStatesAreVerified() {
        WebFormPage webForm = new WebFormPage(driver);
        webForm.open();

        Assert.assertFalse(webForm.isDefaultCheckboxSelected(), "Checkbox should start unchecked");

        webForm.selectDropdownOption("Two");
        webForm.checkDefaultCheckbox();

        Assert.assertEquals(webForm.getSelectedDropdownOption(), "Two", "Dropdown selection did not stick");
        Assert.assertTrue(webForm.isDefaultCheckboxSelected(), "Checkbox should be checked after clicking it");
    }
}
