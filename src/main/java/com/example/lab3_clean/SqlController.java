package com.example.lab3_clean;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
public class SqlController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/execute")
    public String executeSql(@RequestParam String query) {
        String command = query.trim();

        try {
            // 1. Команда додавання (INSERT) для Варіанту 10
            // Приклад: insert worker (name='Oleg', profession='Master', zhred='Zhred-Kyiv')
            if (command.toLowerCase().startsWith("insert")) {
                return handleInsert(command);
            }

            // 2. Команда видалення (DELETE)
            // Приклад: delete worker (id='1')
            else if (command.toLowerCase().startsWith("delete")) {
                return handleDelete(command);
            }

            // 3. Перегляд таблиці (SELECT)
            else if (command.toUpperCase().startsWith("SELECT")) {
                List<Map<String, Object>> result = jdbcTemplate.queryForList(command);
                return "<h1>Результат (Комунгосп):</h1><pre>" + result.toString() + "</pre><br><a href='/'>Назад</a>";
            }

            return "<h1 style='color:red'>Невідома команда. Спробуйте: insert worker... або delete worker...</h1><br><a href='/'>Назад</a>";

        } catch (Exception e) {
            return "<h1 style='color:red'>Помилка:</h1><p>" + e.getMessage() + "</p><br><a href='/'>Назад</a>";
        }
    }

    // --- Логіка додавання Робітника ---
    private String handleInsert(String command) {
        // Шукаємо дані в одинарних лапках: 'значення'
        Pattern p = Pattern.compile("'([^']*)'");
        Matcher m = p.matcher(command);

        // Витягуємо по черзі: Ім'я, Професія, ЖРЕД
        String name = m.find() ? m.group(1) : "Unknown";
        String profession = m.find() ? m.group(1) : "Worker";
        String zhred = m.find() ? m.group(1) : "General";

        // Безпечний SQL-запит (PreparedStatement)
        String sql = "INSERT INTO worker (name, profession, zhred) VALUES (?, ?, ?)";

        int rows = jdbcTemplate.update(sql, name, profession, zhred);

        return "<h1>Успішно додано!</h1>" +
                "<p>Робітник: " + name + "<br>Професія: " + profession + "<br>ЖРЕД: " + zhred + "</p>" +
                "<br><a href='/'>Назад</a>";
    }

    // --- Логіка видалення Робітника ---
    private String handleDelete(String command) {
        // Шукаємо ID: id='1'
        Pattern p = Pattern.compile("id='(\\d+)'");
        Matcher m = p.matcher(command);

        if (m.find()) {
            int id = Integer.parseInt(m.group(1));

            // Безпечний SQL-запит
            String sql = "DELETE FROM worker WHERE id = ?";

            int rows = jdbcTemplate.update(sql, id);
            return "<h1>Видалено!</h1><p>Кількість записів: " + rows + "</p><br><a href='/'>Назад</a>";
        } else {
            return "<h1>Помилка!</h1><p>Не вказано ID.</p><br><a href='/'>Назад</a>";
        }
    }
}