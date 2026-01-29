# Amazon Selenium POM Framework

Bu klasör Amazon sayfasında yaklaşık 100 € değerinde bir kol saatini arayıp sepete eklemek için Java + Selenium Page Object Model (POM) örneğini içerir. Raporlama için ExtentReports kullanır ve locatorlar JSON dosyasında tutulur.

## İçerik
- **POM yapısı**: `pages` paketi
- **Driver yönetimi**: `core` paketi
- **Raporlama**: `reporting` paketi
- **Locatorlar**: `src/test/resources/locators.json`

## Çalıştırma
```bash
cd selenium-amazon-framework
mvn test
```

> Not: Amazon arayüzü dinamik olduğu için bazı locatorlar güncellenmek zorunda kalabilir.
