import com.example.betpilot.helpers.Javascript

const val xp = "xp"

object AllPaanel {
    fun enterCreds(user: String, pass: String) = """
        const usernameInput = $INPUT_USERNAME;
        const passwordInput = $INPUT_PASSWORD;
        const loginButton = $BUTTON_LOGIN;


        usernameInput.value = '$user';
        usernameInput.dispatchEvent(new Event('input'));

        passwordInput.value = '$pass';
        passwordInput.dispatchEvent(new Event('input'));

        loginButton.click();
    """.trimIndent()



    const val INPUT_USERNAME =
        """$xp("/html/body/div[1]/div[2]/div[2]/form/div[1]/input")"""

    const val INPUT_PASSWORD =
        """$xp("/html/body/div[1]/div[2]/div[2]/form/div[2]/input")"""
    const val BUTTON_LOGIN =
        """$xp("/html/body/div[1]/div[2]/div[2]/form/div[3]/button")"""




    const val FOCUS_USERNAME =
        """$INPUT_USERNAME.focus();"""


    const val FOCUS_PASSWORD =
        """$INPUT_PASSWORD.focus();"""

    const val ODDS_BACK_1 =
        """document.querySelector("#odds > div:nth-child(3) > div.main-market > div.table-body > div:nth-child(1) > div.box-1.back.float-left.back.lock.text-center > button")"""

    const val CLICK_ODDS_BACK_1 = ODDS_BACK_1 + Javascript.click

    const val PLACE_BET =
        """document.querySelector("#odds > div:nth-child(3) > div.main-market > div.table-body > div:nth-child(1) > div.box-1.back.float-left.back.lock.text-center > button")"""

    const val CLICK_PLACE_BET =
        PLACE_BET + Javascript.click

    const val CLICK_LOGIN_BUTTON =
        BUTTON_LOGIN + Javascript.click

}
