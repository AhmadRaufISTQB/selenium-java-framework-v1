// Allure Report 3 configuration: https://allurereport.org/docs/v3/configure/
export default {
  name: 'Lumen Market: Selenium test report',
  output: './allure-report',
  historyPath: './allure-history/history.jsonl',
  plugins: {
    awesome: {
      options: {
        reportName: 'Lumen Market: Selenium test report',
        reportLanguage: 'en',
        groupBy: ['epic', 'feature', 'story'],
      },
    },
  },
};
