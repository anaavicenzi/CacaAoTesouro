package com.example.cacaotesouro.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.cacaotesouro.screens.ClueScreen
import com.example.cacaotesouro.screens.HomeScreen
import com.example.cacaotesouro.screens.TreasureScreen
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import androidx.navigation.compose.rememberNavController

/**
 * Função composable central de navegação do app.
 *
 * Responsabilidades:
 * 1. Criar o [NavController] com [rememberNavController] — ele gerencia a pilha de telas (back stack).
 * 2. Definir o [NavHost] — o "container" que exibe o destino atual.
 * 3. Registrar todos os destinos com [composable], associando rota → tela.
 * 4. Passar lambdas de navegação para cada tela (em vez de passar o navController diretamente),
 *    mantendo as telas desacopladas da lógica de navegação.
 *
 * PILHA DE RETORNO (Back Stack):
 * Home → Pista1 → Pista2 → Pista3 → Tesouro
 *
 * Ao pressionar "Voltar" em qualquer tela intermediária, o navController.popBackStack()
 * remove o topo da pilha e volta ao destino anterior.
 *
 * Na TreasureScreen, usamos popUpTo(Home) + inclusive=false para limpar toda a pilha
 * e voltar ao início sem acumular destinos antigos.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavigation() {

    // rememberNavController cria e memoriza o controlador de navegação.
    // Ele DEVE ser criado em um nível alto da hierarquia para que todas as
    // telas filhas possam receber suas lambdas de navegação.
    val navController = rememberNavController()

    // Timer: registra o momento em que a caça ao tesouro começa.
    // Fica aqui no NavHost pois precisa sobreviver às recomposições e ser
    // compartilhado entre HomeScreen e TreasureScreen.
    var startTimeMillis by remember { mutableLongStateOf(0L) }

    // Duração em milissegundos das animações de transição entre telas
    val animDuration = 400

    AnimatedNavHost(
        navController = navController,
        startDestination = AppRoutes.Home.route,  // Destino inicial fixo
        // --- ANIMAÇÕES DE ENTRADA (enterTransition) ---
        // Cada tela entra deslizando da direita para a esquerda
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(animDuration)
            )
        },
        // --- ANIMAÇÕES DE SAÍDA (exitTransition) ---
        // A tela atual sai deslizando para a esquerda
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(animDuration)
            )
        },
        // --- ANIMAÇÕES AO VOLTAR (popEnterTransition) ---
        // Ao pressionar "Voltar", a tela anterior entra da esquerda
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(animDuration)
            )
        },
        // --- ANIMAÇÕES AO SAIR VOLTANDO (popExitTransition) ---
        // A tela atual sai deslizando para a direita
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(animDuration)
            )
        }
    ) {

        // ----------------------------------------------------------------
        // DESTINO: Home
        // ----------------------------------------------------------------
        composable(route = AppRoutes.Home.route) {
            HomeScreen(
                onStartGame = {
                    // Registra o tempo de início ao clicar em "Iniciar"
                    startTimeMillis = System.currentTimeMillis()
                    // Navega para a primeira pista
                    navController.navigate(AppRoutes.Clue1.route)
                }
            )
        }

        // ----------------------------------------------------------------
        // DESTINO: Pista 1
        // ----------------------------------------------------------------
        composable(route = AppRoutes.Clue1.route) {
            ClueScreen(
                clueNumber = 1,
                clueText = "Tenho cidades, mas nenhuma casa mora lá. " +
                        "Tenho montanhas, mas nenhuma árvore cresce. " +
                        "Tenho água, mas nenhum peixe vive nela. " +
                        "O que sou eu?",
                correctAnswer = "mapa",
                onNext = { navController.navigate(AppRoutes.Clue2.route) },
                // popBackStack remove o topo da pilha e volta ao destino anterior
                onBack = { navController.popBackStack() }
            )
        }

        // ----------------------------------------------------------------
        // DESTINO: Pista 2
        // ----------------------------------------------------------------
        composable(route = AppRoutes.Clue2.route) {
            ClueScreen(
                clueNumber = 2,
                clueText = "Quanto mais você tira de mim, maior eu fico. O que sou eu?",
                correctAnswer = "buraco",
                onNext = { navController.navigate(AppRoutes.Clue3.route) },
                onBack = { navController.popBackStack() }
            )
        }

        // ----------------------------------------------------------------
        // DESTINO: Pista 3
        // ----------------------------------------------------------------
        composable(route = AppRoutes.Clue3.route) {
            ClueScreen(
                clueNumber = 3,
                clueText = "Eu falo sem boca e ouço sem ouvidos. " +
                        "Não tenho corpo, mas ganho vida com o vento. O que sou eu?",
                correctAnswer = "eco",
                onNext = { navController.navigate(AppRoutes.Treasure.route) },
                onBack = { navController.popBackStack() }
            )
        }

        // ----------------------------------------------------------------
        // DESTINO: Tesouro
        // ----------------------------------------------------------------
        composable(route = AppRoutes.Treasure.route) {
            TreasureScreen(
                elapsedMillis = System.currentTimeMillis() - startTimeMillis,
                onRestart = {
                    // popUpTo(Home) + inclusive=false:
                    //   Remove da pilha TUDO que está acima de Home,
                    //   mas MANTÉM Home na pilha.
                    // Isso evita acumular: Home→C1→C2→C3→Tesouro→Home→C1...
                    navController.navigate(AppRoutes.Home.route) {
                        popUpTo(AppRoutes.Home.route) { inclusive = false }
                    }
                }
            )
        }
    }
}
