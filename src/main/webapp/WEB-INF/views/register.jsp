<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Créer un compte – inDrive</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/register.css">
</head>
<body>
<main class="page">
  <section class="left">
    <a class="logo" href="${pageContext.request.contextPath}/" aria-label="inDrive"><i>iD</i>inDrive</a>
    <div class="form-wrap">
      <h1>Créer un compte</h1>
      <p class="sub">Rejoignez-nous en quelques secondes.</p>
      <c:if test="${not empty error}"><p class="error" role="alert"><c:out value="${error}"/></p></c:if>
      <form method="post" action="${pageContext.request.contextPath}/register">
        <div class="grid2">
          <div class="field">
            <label for="firstName">Prénom</label>
            <input id="firstName" type="text" name="firstName" value="<c:out value='${param.firstName}'/>" placeholder="Prénom" autocomplete="given-name" required>
          </div>
          <div class="field">
            <label for="lastName">Nom</label>
            <input id="lastName" type="text" name="lastName" value="<c:out value='${param.lastName}'/>" placeholder="Nom" autocomplete="family-name" required>
          </div>
        </div>
        <div class="field">
          <label for="email">Adresse e-mail</label>
          <input id="email" type="email" name="email" value="<c:out value='${param.email}'/>" placeholder="nom@exemple.com" autocomplete="email" required>
        </div>
        <div class="field">
          <label for="phone">Téléphone</label>
          <input id="phone" type="tel" name="phone" value="<c:out value='${param.phone}'/>" placeholder="+212 6 00 00 00 00" autocomplete="tel">
        </div>
        <div class="field">
          <label for="pw">Mot de passe</label>
          <input id="pw" type="password" name="password" placeholder="8 caractères minimum" minlength="8" autocomplete="new-password" required>
        </div>
        <fieldset class="roles">
          <legend>Je m'inscris en tant que</legend>
          <label class="role">
            <input type="radio" name="role" value="offer" ${param.role != 'seeker' ? 'checked' : ''}>
            <span><b>Offer</b>Je propose des depots</span>
          </label>
          <label class="role">
            <input type="radio" name="role" value="seeker" ${param.role == 'offer' ? 'checked' : ''}>
            <span><b>Seeker</b>Je cherche des depots</span>
          </label>
        </fieldset>
        <button class="btn" type="submit">Créer mon compte</button>
      </form>
      <p class="alt">Déjà inscrit ? <a href="${pageContext.request.contextPath}/login">Se connecter</a></p>
    </div>
  </section>
  <section class="right" aria-label="Illustration">
    <h2 class="slogan">Des <mark>courses</mark> équitables au prix que vous fixez ensemble</h2>
  </section>
</main>
</body>
</html>
