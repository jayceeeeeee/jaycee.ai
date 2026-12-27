const container_ratios = document.getElementById('ratios-container');

function display_ratios(ratios) {
	container_ratios.innerHTML = '';
	//
	ratios.forEach(cl => {
		// Create a new element
		const element = document.createElement('div');

		element.className = "ratio";

		element.textContent = "y = x * " + cl['ratio'];

		// Add the element to the container
		container_ratios.appendChild(element);
	});
}