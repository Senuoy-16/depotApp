<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Connexion – inDrive</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=2">
</head>
<body>
<main class="page">
  <section class="left">
    <a class="logo" href="${pageContext.request.contextPath}/" aria-label="inDrive"><i>dp</i>Depot</a>
    <div class="form-wrap">
      <h1>Bon retour</h1>
      <p class="sub">Connectez-vous pour continuer.</p>
      <c:if test="${not empty error}"><p class="error" role="alert"><c:out value="${error}"/></p></c:if>
      <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="field">
          <label for="email">Adresse e-mail</label>
          <input id="email" type="email" name="email" value="<c:out value='${param.email}'/>" placeholder="nom@exemple.com" autocomplete="email" required>
        </div>
        <div class="field">
          <label for="pw">Mot de passe</label>
          <input id="pw" type="password" name="password" placeholder="••••••••" autocomplete="current-password" required>
        </div>
        <button class="btn" type="submit">Se connecter</button>
      </form>
      <p class="alt">Pas encore de compte ? <a href="${pageContext.request.contextPath}/register">Créer un compte</a></p>
    </div>
  </section>
  <section class="right" aria-label="Illustration">
    <h2 class="slogan">Le <mark>stockage</mark> partagé, au prix que vous choisissez ensemble.</h2>
  </section>
</main>
</body>
</html>
