package ru.skypro.homework.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.AdNotFoundException;
import ru.skypro.homework.exception.ForbiddenAccessException;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.CommentService;
import ru.skypro.homework.service.CurrentUserProvider;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Веб-страницы объявлений: список (без авторизации), карточка объявления
 * (без авторизации, комментарии видны только авторизованным), создание,
 * редактирование и удаление (только автор объявления либо администратор).
 */
@Controller
@RequestMapping("/app")
@RequiredArgsConstructor
public class WebAdController {

    private final AdService adService;
    private final CommentService commentService;
    private final CurrentUserProvider currentUserProvider;

    /**
     * Список всех объявлений. Доступен без авторизации.
     */
    @GetMapping("/ads")
    public String listAds(Model model) {
        Ads ads = adService.getAllAds();
        model.addAttribute("ads", ads.getResults());
        model.addAttribute("authenticated", currentUserProvider.isAuthenticated());
        return "ads-list";
    }

    /**
     * Объявления текущего пользователя. Чужие объявления сюда никогда не попадают.
     */
    @GetMapping("/my-ads")
    public String myAds(Model model) {
        Ads ads = adService.getMyAds();
        model.addAttribute("ads", ads.getResults());
        model.addAttribute("pageTitle", "Мои объявления");
        return "my-ads";
    }

    /**
     * Карточка одного объявления вместе с комментариями (комментарии показываются
     * только авторизованным пользователям).
     */
    @GetMapping("/ads/{id}")
    public String adDetail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        ExtendedAd ad;
        try {
            ad = adService.getAdById(id);
        } catch (AdNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/app/ads";
        }

        model.addAttribute("ad", ad);

        boolean authenticated = currentUserProvider.isAuthenticated();
        model.addAttribute("authenticated", authenticated);

        boolean canEdit = false;
        if (authenticated) {
            UserEntity current = currentUserProvider.getCurrentUser();
            canEdit = current.getRole() == Role.ADMIN || current.getEmail().equalsIgnoreCase(ad.getEmail());

            List<Comment> comments = commentService.getComments(id).getResults();
            model.addAttribute("comments", comments);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                    .withZone(ZoneId.systemDefault());
            Map<Integer, String> commentDates = new HashMap<>();
            for (Comment comment : comments) {
                commentDates.put(comment.getPk(), formatter.format(Instant.ofEpochMilli(comment.getCreatedAt())));
            }
            model.addAttribute("commentDates", commentDates);

            model.addAttribute("currentUserId", current.getId());
            model.addAttribute("isAdmin", current.getRole() == Role.ADMIN);
        }
        model.addAttribute("canEdit", canEdit);

        return "ad-detail";
    }

    /**
     * Форма создания нового объявления. Доступна только авторизованным пользователям.
     */
    @GetMapping("/ads/new")
    public String newAdForm(Model model) {
        if (!model.containsAttribute("properties")) {
            model.addAttribute("properties", new CreateOrUpdateAd());
        }
        model.addAttribute("isNew", true);
        return "ad-form";
    }

    /**
     * Создание объявления.
     */
    @PostMapping("/ads/new")
    public String createAd(@ModelAttribute("properties") CreateOrUpdateAd properties,
                            @RequestParam("image") MultipartFile image) {
        var created = adService.createAd(properties, image);
        return "redirect:/app/ads/" + created.getPk();
    }

    /**
     * Форма редактирования объявления. Доступна только автору или администратору.
     */
    @GetMapping("/ads/{id}/edit")
    public String editAdForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        ExtendedAd ad;
        try {
            ad = adService.getAdById(id);
        } catch (AdNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/app/ads";
        }

        UserEntity current = currentUserProvider.getCurrentUser();
        boolean canEdit = current.getRole() == Role.ADMIN || current.getEmail().equalsIgnoreCase(ad.getEmail());
        if (!canEdit) {
            redirectAttributes.addFlashAttribute("errorMessage", "Недостаточно прав для редактирования этого объявления");
            return "redirect:/app/ads/" + id;
        }

        CreateOrUpdateAd properties = new CreateOrUpdateAd(ad.getTitle(), ad.getPrice(), ad.getDescription());
        model.addAttribute("properties", properties);
        model.addAttribute("adId", id);
        model.addAttribute("isNew", false);
        return "ad-form";
    }

    /**
     * Сохранение изменений объявления (текстовые поля и, опционально, новая картинка).
     */
    @PostMapping("/ads/{id}/edit")
    public String updateAd(@PathVariable Long id,
                            @ModelAttribute("properties") CreateOrUpdateAd properties,
                            @RequestParam(value = "image", required = false) MultipartFile image,
                            RedirectAttributes redirectAttributes) {
        try {
            adService.updateAd(id, properties);
            if (image != null && !image.isEmpty()) {
                adService.updateAdImage(id, image);
            }
        } catch (ForbiddenAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/app/ads/" + id;
    }

    /**
     * Удаление объявления. Доступно автору либо администратору.
     */
    @PostMapping("/ads/{id}/delete")
    public String deleteAd(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adService.deleteAd(id);
            redirectAttributes.addFlashAttribute("infoMessage", "Объявление удалено");
        } catch (ForbiddenAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/app/ads/" + id;
        }
        return "redirect:/app/my-ads";
    }
}
