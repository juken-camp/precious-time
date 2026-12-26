from pathlib import Path
from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(executable_path='/usr/bin/chromium', args=['--no-sandbox'])
    page = browser.new_page(locale='ja-JP', viewport={'width':375,'height':812})
    errors = []
    page.on('pageerror', lambda error: errors.append(error))
    page.route('http://localhost/',lambda route: route.fulfill(path='src/main/assets/index.html'))
    page.goto('http://localhost/')
    page.set_default_timeout(2500)
    def click(label):
        page.get_by_role('button',name=label,exact=True).click()
    click('Next')
    click('対比')
    assert '約52分' in page.inner_text('main')
    click('年齢')
    assert '4日' in page.inner_text('main')
    click('休日')
    assert '3時間' in page.inner_text('main')
    page.click('summary')
    page.select_option('#mode','1')
    assert page.inner_text('#result output') == '4.00×'
    click('日々')
    assert '60時間50分' in page.inner_text('output')
    click('30分')
    assert '182時間30分' in page.inner_text('output')
    click('English')
    click('Phone')
    assert 'Android' in page.inner_text('main')
    page.evaluate("""window.Device={history:()=>JSON.stringify({[new Date().toLocaleDateString('sv-SE')]:{ms:3600000,w:2,o:1,apps:{example:[60000,2]}}})}""")
    click('Phone')
    assert '1h' in page.inner_text('output')
    assert not errors, errors
    browser.close()
